/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.renderer.ActiveRenderInfo
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.renderer.texture.TextureManager
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.renderer.vertex.VertexFormat
 *  net.minecraft.client.renderer.vertex.VertexFormatElement
 *  net.minecraft.client.renderer.vertex.VertexFormatElement$EnumType
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.Vec3
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.mixin.AccessorWorldRenderer;
import com.furiah.visuals.module.particles.HookStatus;
import com.furiah.visuals.module.particles.ParticleSprites;
import com.furiah.visuals.module.particles.ParticleTag;
import com.furiah.visuals.module.particles.ParticlesModule;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.setting.ColorSetting;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

final class ParticleRenderer {
    static final int SOURCE_VANILLA = 0;
    static final int SOURCE_NATIVE = 1;
    static final int SOURCE_CUSTOM = 2;
    private static final int VERTEX_INTS = 7;
    private static final int QUAD_INTS = 28;
    private static final int MAX_BATCHES = 64;
    private static final int LIGHT_FULL = 0xF000F0;
    private static final float TWO_PI = (float)Math.PI * 2;
    private final ParticleSprites sprites;
    private int[] quads = new int[14336];
    private int[] quadTexture = new int[512];
    private int[] quadBatch = new int[512];
    private int[] sorted = new int[14336];
    private int quadCount;
    private final int[] batchTexture = new int[64];
    private final int[] batchCount = new int[64];
    private final int[] batchCursor = new int[64];
    private static final int GLOW_FLOATS = 6;
    private float[] glowData = new float[3072];
    private int[] glowAverage = new int[512];
    private int[] glowTint = new int[512];
    private float[] glowDist = new float[512];
    private float[] glowSelect = new float[512];
    private int[] glowVertices = new int[14336];
    private int glowCount;
    private final int[] scratch = new int[28];
    private final float[] px = new float[4];
    private final float[] py = new float[4];
    private final float[] pz = new float[4];
    private final float[] pu = new float[4];
    private final float[] pv = new float[4];
    private final int[] pc = new int[4];
    private final int[] pl = new int[4];
    private ByteBuffer viewSource;
    private IntBuffer view;
    private boolean frameActive;
    private boolean reroute;
    private boolean fastWrite;
    private boolean endSeen = true;
    private boolean broken;
    private long now;
    private double clock;
    private double colorClock;
    private float partialTicks;
    private double camX;
    private double camY;
    private double camZ;
    private float rX;
    private float rZ;
    private float uX;
    private float uY;
    private float uZ;
    private int particlesTex;
    private int blocksTex;
    private WorldRenderer lastWorldRenderer;
    private boolean hasAccessor;
    private VertexFormat lastFormat;
    private int fStride;
    private int fPos;
    private int fUv;
    private int fColor;
    private int fLight;
    private final int[] colorSource = new int[3];
    private final ColorSetting[] customColor = new ColorSetting[3];
    private final boolean[] randomPoint = new boolean[3];
    private boolean colorsMineOnly;
    private float scale;
    private int scaleMask;
    private float pulseAmount;
    private float pulseHz;
    private boolean pulseRandom;
    private int pulseMask;
    private boolean spin;
    private boolean spinRandomStart;
    private float spinSpeed;
    private float spinVariance;
    private int spinDirection;
    private int spinMask;
    private float flickerAmount;
    private float flickerHz;
    private boolean flickerStrobe;
    private boolean flickerOpacity;
    private boolean flickerRandom;
    private int flickerMask;
    private float fadeOut;
    private int fadeMask;
    private float closeFade;
    private int closeMask;
    private boolean fullbright;
    private int fullbrightMask;
    private boolean smooth;
    private int smoothMask;
    private int smoothTex;
    private float smoothInsetU;
    private float smoothInsetV;
    private boolean glow;
    private boolean glowCustom;
    private float glowSize;
    private float glowIntensity;
    private ColorSetting glowColorSetting;
    private int glowMask;
    private int maxGlow;
    private final ImageSet[] images = new ImageSet[]{ImageSet.EMPTY, ImageSet.EMPTY, ImageSet.EMPTY};
    private static final int LUT = 64;
    private final int[][] customLut = new int[][]{new int[64], new int[64], new int[64]};
    private final int[] glowLut = new int[64];
    private boolean measuring;
    private boolean forceMeasuring;
    private long measureUntil;
    private boolean profiling;
    private final GpuTimer gpu = new GpuTimer();
    private final long[] profile = new long[6];
    private final long[] profileTotal = new long[6];
    private int profileFrames;
    private long measuredNanos;
    private long frameStart;
    private int lastParticles;
    private int lastGlows;
    private int lastBatches;
    private float lastMillis;
    private float lastFrameMillis;
    private int frameParticles;
    private static final int TRIG = 1024;
    private static final float[] SIN = new float[1025];

    ParticleRenderer(ParticleSprites sprites) {
        this.sprites = sprites;
    }

    static float glowStrength(int average) {
        return Math.max(0.3f, (float)Math.sqrt((float)(average >>> 24) / 255.0f));
    }

    boolean isFrameActive() {
        return this.frameActive;
    }

    void setMeasuring(boolean on) {
        this.forceMeasuring = on;
    }

    void requestMeasuring() {
        this.measureUntil = System.nanoTime() + 1000000000L;
    }

    void setProfiling(boolean on) {
        this.profiling = on;
        Arrays.fill(this.profileTotal, 0L);
        this.profileFrames = 0;
    }

    String profileReport() {
        StringBuilder sb = new StringBuilder();
        String[] names = new String[]{"process", "glow build", "glow draw", "sort", "copy", "draw"};
        for (int i = 0; i < names.length; ++i) {
            sb.append(names[i]).append(String.format(Locale.ROOT, " %.3f ms", (double)this.profileTotal[i] / 1000000.0 / (double)Math.max(1, this.profileFrames)));
            sb.append(i + 1 < names.length ? ", " : "");
        }
        return sb.append(" (").append(this.profileFrames).append(" frames)").toString();
    }

    int getParticleCount() {
        return this.lastParticles;
    }

    int getGlowCount() {
        return this.lastGlows;
    }

    int getBatchCount() {
        return this.lastBatches;
    }

    float getMillis() {
        return this.lastMillis;
    }

    float getFrameMillis() {
        return this.lastFrameMillis;
    }

    boolean canUseBatches() {
        return !this.broken && this.endSeen && HookStatus.has("drawEnd") && Tessellator.func_178181_a().func_178180_c() instanceof AccessorWorldRenderer;
    }

    boolean isBroken() {
        return this.broken;
    }

    void begin(ParticlesModule module, float partialTicks) {
        WorldRenderer shared;
        this.frameStart = System.nanoTime();
        boolean bl = this.measuring = this.forceMeasuring || this.frameStart < this.measureUntil;
        if (this.quadCount > 0) {
            this.endSeen = false;
        }
        this.quadCount = 0;
        this.glowCount = 0;
        this.frameParticles = 0;
        boolean bl2 = this.frameActive = !this.broken && module.isActive() && HookStatus.has("drawParticle");
        if (!this.frameActive) {
            return;
        }
        long t0 = this.measuring ? System.nanoTime() : 0L;
        this.now = GameClock.nanos();
        this.clock = GameClock.seconds();
        this.colorClock = ColorSetting.clock();
        this.partialTicks = partialTicks;
        this.lastWorldRenderer = shared = Tessellator.func_178181_a().func_178180_c();
        this.hasAccessor = shared instanceof AccessorWorldRenderer;
        this.reroute = this.canUseBatches();
        this.fastWrite = this.reroute && !OptiFineCompat.shadersActive();
        Vec3 cam = ActiveRenderInfo.func_178804_a();
        this.camX = cam.field_72450_a;
        this.camY = cam.field_72448_b;
        this.camZ = cam.field_72449_c;
        this.readSettings(module);
        if (this.measuring) {
            this.measuredNanos = System.nanoTime() - t0;
        }
    }

    private void readSettings(ParticlesModule m) {
        int kind;
        for (kind = 1; kind <= 2; ++kind) {
            ParticlesModule.ColorSource source = m.colorSource(kind).get();
            this.colorSource[kind] = source == ParticlesModule.ColorSource.NATIVE ? 1 : (source == ParticlesModule.ColorSource.CUSTOM ? 2 : 0);
            this.customColor[kind] = m.customColor(kind);
            this.randomPoint[kind] = m.randomPoint(kind).get();
            this.images[kind] = this.reroute ? m.imageSet(kind) : ImageSet.EMPTY;
        }
        this.colorsMineOnly = m.colorScope.get() == ParticlesModule.Scope.MINE;
        this.scale = m.scale.getFloat();
        this.scaleMask = m.scaleApplies.get().mask;
        this.pulseAmount = m.pulseAmount.getFloat() / 100.0f;
        this.pulseHz = m.pulseSpeed.getFloat();
        this.pulseRandom = m.pulseRandom.get();
        this.pulseMask = m.pulseApplies.get().mask;
        this.spin = m.spin.get();
        this.spinSpeed = (float)Math.toRadians(m.spinSpeed.get());
        this.spinVariance = m.spinVariance.getFloat() / 100.0f;
        this.spinDirection = m.spinDirection.get().ordinal();
        this.spinRandomStart = m.spinRandomStart.get();
        this.spinMask = m.spinApplies.get().mask;
        this.flickerAmount = m.flickerAmount.getFloat() / 100.0f;
        this.flickerHz = m.flickerSpeed.getFloat();
        this.flickerStrobe = m.flickerStyle.get() == ParticlesModule.FlickerStyle.STROBE;
        this.flickerOpacity = m.flickerAffects.get() == ParticlesModule.FlickerTarget.OPACITY;
        this.flickerRandom = m.flickerRandom.get();
        this.flickerMask = m.flickerApplies.get().mask;
        this.fadeOut = m.fadeOut.getFloat() / 100.0f;
        this.fadeMask = m.fadeApplies.get().mask;
        this.closeFade = m.closeFade.getFloat();
        this.closeMask = m.closeApplies.get().mask;
        this.fullbright = m.fullbright.get();
        this.fullbrightMask = m.fullbrightApplies.get().mask;
        this.smooth = m.smoothFiltering.get() && this.reroute;
        this.smoothMask = m.smoothApplies.get().mask;
        this.smoothTex = this.smooth ? this.sprites.smoothTexture() : -1;
        this.smoothInsetU = 0.5f / (float)Math.max(1, this.sprites.width());
        this.smoothInsetV = 0.5f / (float)Math.max(1, this.sprites.height());
        this.glow = m.glow.get() && this.reroute;
        this.glowSize = m.glowSize.getFloat();
        this.glowIntensity = m.glowIntensity.getFloat();
        this.glowCustom = m.glowColorMode.get() == ParticlesModule.GlowColor.CUSTOM;
        this.glowColorSetting = m.glowColor;
        this.glowMask = m.glowApplies.get().mask;
        this.maxGlow = m.maxGlowing.getInt();
        for (kind = 1; kind <= 2; ++kind) {
            if (this.colorSource[kind] != 2) continue;
            this.fillLut(this.customLut[kind], this.customColor[kind]);
        }
        if (this.glow && this.glowCustom) {
            this.fillLut(this.glowLut, this.glowColorSetting);
        }
        if (this.reroute) {
            TextureManager tm = Minecraft.func_71410_x().func_110434_K();
            ITextureObject particles = tm.func_110581_b(ParticleSprites.PARTICLES);
            ITextureObject blocks = tm.func_110581_b(TextureMap.field_110575_b);
            this.particlesTex = particles == null ? -1 : particles.func_110552_b();
            int n = this.blocksTex = blocks == null ? -1 : blocks.func_110552_b();
            if (this.particlesTex <= 0 || this.blocksTex <= 0) {
                this.reroute = false;
                this.fastWrite = false;
                this.smooth = false;
                this.glow = false;
                this.images[1] = ImageSet.EMPTY;
                this.images[2] = ImageSet.EMPTY;
            }
        }
    }

    void draw(EntityFX fx, WorldRenderer wr, Entity entity, float pt, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        if (wr != this.lastWorldRenderer) {
            this.lastWorldRenderer = wr;
            this.hasAccessor = wr instanceof AccessorWorldRenderer;
        }
        int start = this.vertexCount(wr);
        fx.func_180434_a(wr, entity, pt, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
        int end = this.vertexCount(wr);
        int n = end - start;
        if (n < 4 || (n & 3) != 0) {
            return;
        }
        boolean timed = (this.measuring || this.profiling) && (this.frameParticles & 7) == 0;
        long t0 = timed ? System.nanoTime() : 0L;
        this.rX = rotationX;
        this.rZ = rotationYZ;
        this.uX = rotationXY;
        this.uY = rotationZ;
        this.uZ = rotationXZ;
        try {
            this.process(fx, (ParticleTag)fx, wr, start, end);
            ++this.frameParticles;
        }
        catch (LinkageError | RuntimeException e) {
            this.broken = true;
            this.frameActive = false;
            ParticlesModule.reportRenderError(e);
        }
        if (timed) {
            long dt = (System.nanoTime() - t0) * 8L;
            this.measuredNanos += dt;
            this.profile[0] = this.profile[0] + dt;
        }
    }

    private int vertexCount(WorldRenderer wr) {
        return this.hasAccessor ? ((AccessorWorldRenderer)wr).getFvVertexCount() : wr.func_178989_h();
    }

    private IntBuffer view(ByteBuffer buffer) {
        if (buffer != this.viewSource) {
            this.viewSource = buffer;
            ByteBuffer d = buffer.duplicate();
            d.order(ByteOrder.nativeOrder());
            d.clear();
            this.view = d.asIntBuffer();
        }
        return this.view;
    }

    private boolean layout(VertexFormat format) {
        if (format == this.lastFormat) {
            return this.fStride > 0;
        }
        this.lastFormat = format;
        this.fStride = 0;
        this.fLight = -1;
        this.fColor = -1;
        this.fUv = -1;
        this.fPos = -1;
        List elements = format.func_177343_g();
        block5: for (int i = 0; i < elements.size(); ++i) {
            VertexFormatElement e = (VertexFormatElement)elements.get(i);
            int offset = format.func_181720_d(i);
            switch (e.func_177375_c()) {
                case POSITION: {
                    if (e.func_177367_b() != VertexFormatElement.EnumType.FLOAT || e.func_177370_d() != 3) continue block5;
                    this.fPos = offset;
                    continue block5;
                }
                case UV: {
                    if (e.func_177369_e() == 0 && e.func_177367_b() == VertexFormatElement.EnumType.FLOAT && e.func_177370_d() == 2) {
                        this.fUv = offset;
                        continue block5;
                    }
                    if (e.func_177369_e() != 1 || e.func_177367_b() != VertexFormatElement.EnumType.SHORT || e.func_177370_d() != 2) continue block5;
                    this.fLight = offset;
                    continue block5;
                }
                case COLOR: {
                    if (e.func_177367_b() != VertexFormatElement.EnumType.UBYTE || e.func_177370_d() != 4) continue block5;
                    this.fColor = offset;
                    continue block5;
                }
            }
        }
        if (this.fPos >= 0 && this.fUv >= 0 && this.fColor >= 0) {
            this.fStride = format.func_177338_f();
        }
        return this.fStride > 0;
    }

    private void process(EntityFX fx, ParticleTag tag, WorldRenderer wr, int start, int end) {
        int slot;
        VertexFormat format = wr.func_178973_g();
        if (!this.layout(format)) {
            return;
        }
        boolean batchable = this.reroute && this.hasAccessor && format == DefaultVertexFormats.field_181704_d && this.fLight >= 0;
        ByteBuffer buf = wr.func_178966_f();
        int t = tag.getFvTag();
        int kind = t & 3;
        int bit = 1 << kind;
        int seed = tag.getFvSeed();
        boolean mine = (t & 4) != 0;
        int layer = fx.func_70537_b();
        float life = this.fadeOut > 0.0f || this.colorSource[kind] == 2 || this.glowCustom ? Math.max(0.0f, Math.min(1.0f, ((float)tag.getFvAge() + this.partialTicks) / (float)Math.max(1, tag.getFvMaxAge()))) : 0.0f;
        ImageSet set = this.images[kind];
        int image = -1;
        if ((t & 0x10) != 0 && batchable && set.textures.length > 0 && set.textures[slot = ((t & 0xFF00) >>> 8) % set.textures.length] > 0) {
            image = slot;
        }
        float s = 1.0f;
        if ((this.scaleMask & bit) != 0) {
            s *= this.scale;
        }
        if (this.pulseAmount > 0.0f && (this.pulseMask & bit) != 0) {
            double cycles = this.clock * (double)this.pulseHz + (double)(this.pulseRandom ? (float)(seed & 0xFF) * 0.00390625f : 0.0f);
            s *= Math.max(0.0f, 1.0f + this.pulseAmount * ParticleRenderer.sin((float)(cycles - Math.floor(cycles)) * ((float)Math.PI * 2)));
        }
        if (image >= 0) {
            s *= set.scale;
        }
        float angle = 0.0f;
        if (this.spin && (this.spinMask & bit) != 0) {
            float dir = this.spinDirection == 1 ? 1.0f : (this.spinDirection == 2 ? -1.0f : ((seed >>> 8 & 1) == 0 ? -1.0f : 1.0f));
            float speed = this.spinSpeed * (1.0f + this.spinVariance * ((float)(seed >>> 9 & 0xFF) * 0.007843138f - 1.0f));
            float startAngle = this.spinRandomStart ? (float)(seed >>> 17 & 0xFF) * 0.024543693f : 0.0f;
            angle = startAngle + dir * speed * (float)((double)(this.now - tag.getFvBorn()) * 1.0E-9);
        }
        int source = this.colorSource[kind];
        if (this.colorsMineOnly && !mine) {
            source = 0;
        }
        if ((t & 8) != 0 && image < 0 && source == 1) {
            source = 0;
        }
        int custom = source == 2 ? this.customLut[kind][this.randomPoint[kind] ? seed >>> 25 & 0x3F : ParticleRenderer.lutIndex(life)] : 0;
        float bright = 1.0f;
        float alpha = 1.0f;
        if (this.flickerAmount > 0.0f && (this.flickerMask & bit) != 0) {
            float k = this.flicker(seed);
            if (this.flickerOpacity) {
                alpha *= k;
            } else {
                bright *= k;
            }
        }
        if (this.fadeOut > 0.0f && (this.fadeMask & bit) != 0 && life > 1.0f - this.fadeOut) {
            float f = Math.max(0.0f, Math.min(1.0f, (1.0f - life) / this.fadeOut));
            alpha *= f * f * (3.0f - 2.0f * f);
        }
        boolean smoothed = batchable && image < 0 && this.smooth && this.smoothTex > 0 && layer != 1 && (this.smoothMask & bit) != 0;
        boolean glows = this.glow && batchable && (this.glowMask & bit) != 0;
        boolean full = glows || this.fullbright && (this.fullbrightMask & bit) != 0;
        boolean closeFades = this.closeFade > 0.0f && (this.closeMask & bit) != 0;
        boolean seeThrough = alpha < 1.0f || closeFades || source == 2 && custom >>> 24 < 255;
        boolean batch = batchable && (image >= 0 || smoothed || glows || seeThrough && fx.func_174838_j() == 1.0f);
        float cos = angle == 0.0f ? 1.0f : ParticleRenderer.cos(angle);
        float sin = angle == 0.0f ? 0.0f : ParticleRenderer.sin(angle);
        boolean moves = s != 1.0f || angle != 0.0f;
        for (int v0 = start; v0 < end; v0 += 4) {
            float dv;
            int texture;
            int base = v0 * this.fStride;
            for (int i = 0; i < 4; ++i) {
                int o = base + i * this.fStride;
                this.px[i] = buf.getFloat(o + this.fPos);
                this.py[i] = buf.getFloat(o + this.fPos + 4);
                this.pz[i] = buf.getFloat(o + this.fPos + 8);
                this.pu[i] = buf.getFloat(o + this.fUv);
                this.pv[i] = buf.getFloat(o + this.fUv + 4);
                this.pc[i] = buf.getInt(o + this.fColor);
                this.pl[i] = this.fLight >= 0 ? buf.getInt(o + this.fLight) : 0;
            }
            float cx = (this.px[0] + this.px[1] + this.px[2] + this.px[3]) * 0.25f;
            float cy = (this.py[0] + this.py[1] + this.py[2] + this.py[3]) * 0.25f;
            float cz = (this.pz[0] + this.pz[1] + this.pz[2] + this.pz[3]) * 0.25f;
            float uMin = Math.min(Math.min(this.pu[0], this.pu[1]), Math.min(this.pu[2], this.pu[3]));
            float uMax = Math.max(Math.max(this.pu[0], this.pu[1]), Math.max(this.pu[2], this.pu[3]));
            float vMin = Math.min(Math.min(this.pv[0], this.pv[1]), Math.min(this.pv[2], this.pv[3]));
            float vMax = Math.max(Math.max(this.pv[0], this.pv[1]), Math.max(this.pv[2], this.pv[3]));
            float oa = (this.px[0] - cx) * this.rX + (this.pz[0] - cz) * this.rZ;
            float ob = (this.px[0] - cx) * this.uX + (this.py[0] - cy) * this.uY + (this.pz[0] - cz) * this.uZ;
            float half = Math.max(Math.abs(oa), Math.abs(ob));
            if (moves && angle == 0.0f) {
                for (int i = 0; i < 4; ++i) {
                    this.px[i] = cx + (this.px[i] - cx) * s;
                    this.py[i] = cy + (this.py[i] - cy) * s;
                    this.pz[i] = cz + (this.pz[i] - cz) * s;
                }
            } else if (moves) {
                float sc = s * cos;
                float ss = s * sin;
                for (int i = 0; i < 4; ++i) {
                    float ox = this.px[i] - cx;
                    float oy = this.py[i] - cy;
                    float oz = this.pz[i] - cz;
                    float a = ox * this.rX + oz * this.rZ;
                    float b = ox * this.uX + oy * this.uY + oz * this.uZ;
                    float na = a * sc - b * ss;
                    float nb = a * ss + b * sc;
                    this.px[i] = cx + na * this.rX + nb * this.uX;
                    this.py[i] = cy + nb * this.uY;
                    this.pz[i] = cz + na * this.rZ + nb * this.uZ;
                }
            }
            float quadAlpha = alpha;
            if (closeFades) {
                float dx = cx - (float)this.camX;
                float dy = cy - (float)this.camY;
                float dz = cz - (float)this.camZ;
                float f = Math.min(1.0f, (float)Math.sqrt(dx * dx + dy * dy + dz * dz) / this.closeFade);
                quadAlpha *= f * f * (3.0f - 2.0f * f);
            }
            if (this.pc[0] == this.pc[1] && this.pc[1] == this.pc[2] && this.pc[2] == this.pc[3]) {
                int c;
                this.pc[2] = this.pc[3] = (c = ParticleRenderer.shade(this.pc[0], source, custom, bright, quadAlpha));
                this.pc[1] = this.pc[3];
                this.pc[0] = this.pc[3];
            } else {
                for (int i = 0; i < 4; ++i) {
                    this.pc[i] = ParticleRenderer.shade(this.pc[i], source, custom, bright, quadAlpha);
                }
            }
            if (full) {
                this.pl[3] = 0xF000F0;
                this.pl[2] = 0xF000F0;
                this.pl[1] = 0xF000F0;
                this.pl[0] = 0xF000F0;
            }
            if (image >= 0) {
                texture = set.textures[image];
                float du = uMax - uMin;
                dv = vMax - vMin;
                float iu = du > 0.0f ? 1.0f / du : 0.0f;
                float ivv = dv > 0.0f ? 1.0f / dv : 0.0f;
                for (int i = 0; i < 4; ++i) {
                    this.pu[i] = du > 0.0f ? (this.pu[i] - uMin) * iu : 0.5f;
                    this.pv[i] = dv > 0.0f ? (this.pv[i] - vMin) * ivv : 0.5f;
                }
            } else if (smoothed) {
                texture = this.smoothTex;
                float du = uMax - uMin;
                dv = vMax - vMin;
                if (du > 2.0f * this.smoothInsetU && dv > 2.0f * this.smoothInsetV) {
                    float ku = (du - 2.0f * this.smoothInsetU) / du;
                    float kv = (dv - 2.0f * this.smoothInsetV) / dv;
                    for (int i = 0; i < 4; ++i) {
                        this.pu[i] = uMin + this.smoothInsetU + (this.pu[i] - uMin) * ku;
                        this.pv[i] = vMin + this.smoothInsetV + (this.pv[i] - vMin) * kv;
                    }
                }
            } else {
                int n = texture = layer == 1 ? this.blocksTex : this.particlesTex;
            }
            if (glows) {
                float strength;
                int average;
                if (image >= 0) {
                    average = set.averages[image];
                    strength = set.glowStrength[image];
                } else if (layer == 1) {
                    average = this.sprites.snowballAverage();
                    strength = 1.0f;
                } else {
                    int cell = ParticleSprites.cell(uMin, vMin);
                    average = this.sprites.cellAverage(cell);
                    strength = this.sprites.cellGlowStrength(cell);
                }
                this.addGlow(cx, cy, cz, half * s * this.glowSize, average, strength, this.pc[0], life);
            }
            if (batch) {
                this.store(texture);
                continue;
            }
            for (int i = 0; i < 4; ++i) {
                int o = base + i * this.fStride;
                buf.putFloat(o + this.fPos, this.px[i]);
                buf.putFloat(o + this.fPos + 4, this.py[i]);
                buf.putFloat(o + this.fPos + 8, this.pz[i]);
                buf.putInt(o + this.fColor, this.pc[i]);
                if (this.fLight < 0) continue;
                buf.putInt(o + this.fLight, this.pl[i]);
            }
        }
        if (batch) {
            ((AccessorWorldRenderer)wr).setFvVertexCount(start);
        }
    }

    private float flicker(int seed) {
        double x = this.clock * (double)this.flickerHz + (this.flickerRandom ? (double)ParticleRenderer.rand(seed, 6) * 64.0 : 0.0);
        if (this.flickerStrobe) {
            return x - Math.floor(x) < 0.5 ? 1.0f : 1.0f - this.flickerAmount;
        }
        long i = (long)Math.floor(x);
        float f = (float)(x - (double)i);
        int salt = this.flickerRandom ? seed : 0;
        float n0 = ParticleRenderer.hash01(salt, (int)i);
        float n1 = ParticleRenderer.hash01(salt, (int)(i + 1L));
        float k = f * f * (3.0f - 2.0f * f);
        return 1.0f - this.flickerAmount * (n0 + (n1 - n0) * k);
    }

    private void fillLut(int[] lut, ColorSetting color) {
        for (int i = 0; i < 64; ++i) {
            lut[i] = color.getColor((float)i / 63.0f, this.colorClock);
        }
    }

    private static int lutIndex(float position) {
        int i = (int)(position * 63.0f + 0.5f);
        return i < 0 ? 0 : (i >= 64 ? 63 : i);
    }

    private static int mul255(int x, int y) {
        int t = x * y + 128;
        return t + (t >> 8) >> 8;
    }

    private static int shade(int c, int source, int custom, float bright, float alpha) {
        int r = c & 0xFF;
        int g = c >>> 8 & 0xFF;
        int b = c >>> 16 & 0xFF;
        int a = c >>> 24;
        if (source == 1) {
            b = 255;
            g = 255;
            r = 255;
        } else if (source == 2) {
            r = custom >> 16 & 0xFF;
            g = custom >> 8 & 0xFF;
            b = custom & 0xFF;
            a = ParticleRenderer.mul255(a, custom >>> 24);
        }
        if (bright != 1.0f) {
            r = (int)((float)r * bright);
            g = (int)((float)g * bright);
            b = (int)((float)b * bright);
        }
        if (alpha != 1.0f) {
            a = Math.min(255, (int)((float)a * alpha + 0.5f));
        }
        return r | g << 8 | b << 16 | a << 24;
    }

    private int glowColor(int average, float strength, int tint, float life) {
        int b;
        int g;
        int r;
        float a = (float)(tint >>> 24) / 255.0f * this.glowIntensity * strength;
        if (this.glowCustom) {
            int c = this.glowLut[ParticleRenderer.lutIndex(life)];
            r = c >> 16 & 0xFF;
            g = c >> 8 & 0xFF;
            b = c & 0xFF;
            a *= (float)(c >>> 24) * 0.003921569f;
            int lum = Math.max(tint & 0xFF, Math.max(tint >>> 8 & 0xFF, tint >>> 16 & 0xFF));
            r = ParticleRenderer.mul255(r, lum);
            g = ParticleRenderer.mul255(g, lum);
            b = ParticleRenderer.mul255(b, lum);
        } else {
            r = ParticleRenderer.mul255(average >> 16 & 0xFF, tint & 0xFF);
            g = ParticleRenderer.mul255(average >> 8 & 0xFF, tint >>> 8 & 0xFF);
            b = ParticleRenderer.mul255(average & 0xFF, tint >>> 16 & 0xFF);
        }
        if (a > 1.0f) {
            r = Math.min(255, (int)((float)r * a));
            g = Math.min(255, (int)((float)g * a));
            b = Math.min(255, (int)((float)b * a));
            a = 1.0f;
        }
        return (int)(a * 255.0f + 0.5f) << 24 | r << 16 | g << 8 | b;
    }

    private void store(int texture) {
        int[] q;
        if (this.quadCount == this.quadTexture.length) {
            int n = this.quadCount * 2;
            q = new int[n * 28];
            System.arraycopy(this.quads, 0, q, 0, this.quadCount * 28);
            this.quads = q;
            int[] tx = new int[n];
            System.arraycopy(this.quadTexture, 0, tx, 0, this.quadCount);
            this.quadTexture = tx;
            this.quadBatch = new int[n];
            this.sorted = new int[n * 28];
        }
        int o = this.quadCount * 28;
        q = this.quads;
        int i = 0;
        while (i < 4) {
            q[o] = Float.floatToRawIntBits(this.px[i]);
            q[o + 1] = Float.floatToRawIntBits(this.py[i]);
            q[o + 2] = Float.floatToRawIntBits(this.pz[i]);
            q[o + 3] = Float.floatToRawIntBits(this.pu[i]);
            q[o + 4] = Float.floatToRawIntBits(this.pv[i]);
            q[o + 5] = this.pc[i];
            q[o + 6] = this.pl[i];
            ++i;
            o += 7;
        }
        this.quadTexture[this.quadCount++] = texture;
    }

    private void addGlow(float x, float y, float z, float half, int average, float strength, int tint, float life) {
        if (tint >>> 24 == 0 || half <= 0.0f) {
            return;
        }
        if (this.glowCount == this.glowTint.length) {
            int n = this.glowCount * 2;
            float[] d = new float[n * 6];
            System.arraycopy(this.glowData, 0, d, 0, this.glowCount * 6);
            this.glowData = d;
            int[] a = new int[n];
            System.arraycopy(this.glowAverage, 0, a, 0, this.glowCount);
            this.glowAverage = a;
            int[] t = new int[n];
            System.arraycopy(this.glowTint, 0, t, 0, this.glowCount);
            this.glowTint = t;
            float[] dist = new float[n];
            System.arraycopy(this.glowDist, 0, dist, 0, this.glowCount);
            this.glowDist = dist;
            this.glowSelect = new float[n];
            this.glowVertices = new int[n * 28];
        }
        int o = this.glowCount * 6;
        this.glowData[o] = x;
        this.glowData[o + 1] = y;
        this.glowData[o + 2] = z;
        this.glowData[o + 3] = half;
        this.glowData[o + 4] = strength;
        this.glowData[o + 5] = life;
        this.glowAverage[this.glowCount] = average;
        this.glowTint[this.glowCount] = tint;
        float dx = x - (float)this.camX;
        float dy = y - (float)this.camY;
        float dz = z - (float)this.camZ;
        this.glowDist[this.glowCount] = dx * dx + dy * dy + dz * dz;
        ++this.glowCount;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void end() {
        long t0;
        this.endSeen = true;
        this.lastParticles = this.frameParticles;
        if (!this.frameActive || this.quadCount == 0 && this.glowCount == 0) {
            this.lastGlows = 0;
            this.lastBatches = 0;
            this.finishMeasure(0L);
            this.quadCount = 0;
            this.glowCount = 0;
            return;
        }
        long l = t0 = this.measuring ? System.nanoTime() : 0L;
        if (this.profiling) {
            this.gpu.begin();
        }
        try {
            Tessellator tess = Tessellator.func_178181_a();
            WorldRenderer wr = tess.func_178180_c();
            GlStateManager.func_179147_l();
            GlStateManager.func_179132_a((boolean)false);
            GlStateManager.func_179092_a((int)516, (float)0.003921569f);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.lastGlows = this.glowCount > 0 ? this.drawGlows(tess, wr) : 0;
            GlStateManager.func_179112_b((int)770, (int)771);
            this.lastBatches = this.quadCount > 0 ? this.drawQuads(tess, wr) : 0;
        }
        catch (LinkageError | RuntimeException e) {
            this.broken = true;
            ParticlesModule.reportRenderError(e);
        }
        finally {
            GlStateManager.func_179132_a((boolean)true);
            GlStateManager.func_179112_b((int)770, (int)771);
            GlStateManager.func_179084_k();
            GlStateManager.func_179092_a((int)516, (float)0.1f);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.quadCount = 0;
            this.glowCount = 0;
            if (this.profiling) {
                this.gpu.end();
            }
        }
        this.finishMeasure(this.measuring ? System.nanoTime() - t0 : 0L);
    }

    float getGpuMillis() {
        return this.gpu.millis();
    }

    private void finishMeasure(long endNanos) {
        this.lastFrameMillis = (float)(System.nanoTime() - this.frameStart) / 1000000.0f;
        if (this.measuring) {
            this.lastMillis = (float)(this.measuredNanos + endNanos) / 1000000.0f;
            this.measuredNanos = 0L;
        }
        if (this.profiling) {
            for (int i = 0; i < this.profile.length; ++i) {
                int n = i;
                this.profileTotal[n] = this.profileTotal[n] + this.profile[i];
                this.profile[i] = 0L;
            }
            ++this.profileFrames;
        }
    }

    private int drawQuads(Tessellator tess, WorldRenderer wr) {
        int i;
        long t0 = this.profiling ? System.nanoTime() : 0L;
        int batches = 0;
        for (i = 0; i < this.quadCount; ++i) {
            int b;
            int texture = this.quadTexture[i];
            for (b = 0; b < batches && this.batchTexture[b] != texture; ++b) {
            }
            if (b == batches) {
                if (batches == 64) {
                    b = 0;
                } else {
                    this.batchTexture[batches] = texture;
                    this.batchCount[batches] = 0;
                    ++batches;
                }
            }
            int n = b;
            this.batchCount[n] = this.batchCount[n] + 1;
            this.quadBatch[i] = b;
        }
        int cursor = 0;
        for (int b = 0; b < batches; ++b) {
            this.batchCursor[b] = cursor;
            cursor += this.batchCount[b];
        }
        for (i = 0; i < this.quadCount; ++i) {
            int n = this.quadBatch[i];
            int n2 = this.batchCursor[n];
            this.batchCursor[n] = n2 + 1;
            System.arraycopy(this.quads, i * 28, this.sorted, n2 * 28, 28);
        }
        long t1 = this.profiling ? System.nanoTime() : 0L;
        int first = 0;
        for (int b = 0; b < batches; ++b) {
            GlStateManager.func_179144_i((int)this.batchTexture[b]);
            wr.func_181668_a(7, DefaultVertexFormats.field_181704_d);
            long w0 = this.profiling ? System.nanoTime() : 0L;
            this.write(wr, this.sorted, first * 28, this.batchCount[b] * 28);
            long w1 = this.profiling ? System.nanoTime() : 0L;
            tess.func_78381_a();
            if (this.profiling) {
                this.profile[4] = this.profile[4] + (w1 - w0);
                this.profile[5] = this.profile[5] + (System.nanoTime() - w1);
            }
            first += this.batchCount[b];
        }
        if (this.profiling) {
            this.profile[3] = this.profile[3] + (t1 - t0);
        }
        return batches;
    }

    private void write(WorldRenderer wr, int[] src, int off, int len) {
        if (this.fastWrite && wr.func_178973_g() == DefaultVertexFormats.field_181704_d) {
            ByteBuffer buffer = wr.func_178966_f();
            AccessorWorldRenderer acc = (AccessorWorldRenderer)wr;
            int count = acc.getFvVertexCount();
            if (((long)count * 7L + (long)len) * 4L <= (long)buffer.capacity()) {
                IntBuffer iv = this.view(buffer);
                iv.position(count * 7);
                iv.put(src, off, len);
                acc.setFvVertexCount(count + len / 7);
                return;
            }
        }
        boolean bulk = wr.func_178973_g() == DefaultVertexFormats.field_181704_d;
        for (int o = off; o < off + len; o += 28) {
            if (bulk) {
                System.arraycopy(src, o, this.scratch, 0, 28);
                wr.func_178981_a(this.scratch);
                continue;
            }
            int i = 0;
            int v = o;
            while (i < 4) {
                int c = src[v + 5];
                int l = src[v + 6];
                wr.func_181662_b((double)Float.intBitsToFloat(src[v]), (double)Float.intBitsToFloat(src[v + 1]), (double)Float.intBitsToFloat(src[v + 2])).func_181673_a((double)Float.intBitsToFloat(src[v + 3]), (double)Float.intBitsToFloat(src[v + 4])).func_181669_b(c & 0xFF, c >>> 8 & 0xFF, c >>> 16 & 0xFF, c >>> 24).func_181671_a(l >>> 16 & 0xFFFF, l & 0xFFFF).func_181675_d();
                ++i;
                v += 7;
            }
        }
    }

    private int drawGlows(Tessellator tess, WorldRenderer wr) {
        long t0 = this.profiling ? System.nanoTime() : 0L;
        float limit = Float.MAX_VALUE;
        int allowed = this.glowCount;
        if (this.glowCount > this.maxGlow) {
            System.arraycopy(this.glowDist, 0, this.glowSelect, 0, this.glowCount);
            limit = ParticleRenderer.select(this.glowSelect, this.glowCount, this.maxGlow - 1);
            allowed = this.maxGlow;
        }
        int drawn = 0;
        int[] out = this.glowVertices;
        for (int i = 0; i < this.glowCount && drawn < allowed; ++i) {
            if (this.glowDist[i] > limit) continue;
            int o = i * 6;
            float x = this.glowData[o];
            float y = this.glowData[o + 1];
            float z = this.glowData[o + 2];
            float h = this.glowData[o + 3];
            int argb = this.glowColor(this.glowAverage[i], this.glowData[o + 4], this.glowTint[i], this.glowData[o + 5]);
            if (argb >>> 24 == 0) continue;
            int c = argb >> 16 & 0xFF | argb & 0xFF00 | (argb & 0xFF) << 16 | argb & 0xFF000000;
            int v = drawn * 28;
            ParticleRenderer.glowVertex(out, v, x - this.rX * h - this.uX * h, y - this.uY * h, z - this.rZ * h - this.uZ * h, 1.0f, 1.0f, c);
            ParticleRenderer.glowVertex(out, v + 7, x - this.rX * h + this.uX * h, y + this.uY * h, z - this.rZ * h + this.uZ * h, 1.0f, 0.0f, c);
            ParticleRenderer.glowVertex(out, v + 14, x + this.rX * h + this.uX * h, y + this.uY * h, z + this.rZ * h + this.uZ * h, 0.0f, 0.0f, c);
            ParticleRenderer.glowVertex(out, v + 21, x + this.rX * h - this.uX * h, y - this.uY * h, z + this.rZ * h - this.uZ * h, 0.0f, 1.0f, c);
            ++drawn;
        }
        if (drawn == 0) {
            return 0;
        }
        long t1 = this.profiling ? System.nanoTime() : 0L;
        Textures.ensureLoaded();
        GlStateManager.func_179144_i((int)Textures.GLOW);
        GlStateManager.func_179112_b((int)770, (int)1);
        wr.func_181668_a(7, DefaultVertexFormats.field_181704_d);
        this.write(wr, out, 0, drawn * 28);
        tess.func_78381_a();
        GlStateManager.func_179112_b((int)770, (int)771);
        if (this.profiling) {
            long t2 = System.nanoTime();
            this.profile[1] = this.profile[1] + (t1 - t0);
            this.profile[2] = this.profile[2] + (t2 - t1);
        }
        return drawn;
    }

    private static void glowVertex(int[] out, int o, float x, float y, float z, float u, float v, int color) {
        out[o] = Float.floatToRawIntBits(x);
        out[o + 1] = Float.floatToRawIntBits(y);
        out[o + 2] = Float.floatToRawIntBits(z);
        out[o + 3] = Float.floatToRawIntBits(u);
        out[o + 4] = Float.floatToRawIntBits(v);
        out[o + 5] = color;
        out[o + 6] = 0xF000F0;
    }

    private static float select(float[] a, int n, int k) {
        int lo = 0;
        int hi = n - 1;
        while (lo < hi) {
            float pivot = a[lo + hi >>> 1];
            int i = lo;
            int j = hi;
            while (i <= j) {
                while (a[i] < pivot) {
                    ++i;
                }
                while (a[j] > pivot) {
                    --j;
                }
                if (i > j) continue;
                float t = a[i];
                a[i] = a[j];
                a[j] = t;
                ++i;
                --j;
            }
            if (k <= j) {
                hi = j;
                continue;
            }
            if (k < i) break;
            lo = i;
        }
        return a[k];
    }

    static float sin(float radians) {
        float x = radians * 162.97466f;
        int i = (int)x;
        if (x < (float)i) {
            --i;
        }
        float f = x - (float)i;
        return SIN[i &= 0x3FF] + (SIN[i + 1] - SIN[i]) * f;
    }

    static float cos(float radians) {
        return ParticleRenderer.sin(radians + 1.5707964f);
    }

    static float rand(int seed, int salt) {
        int h = seed * -1640531527 + salt * -2048144789;
        h ^= h >>> 16;
        h *= 2146121005;
        h ^= h >>> 15;
        h *= -2073254261;
        h ^= h >>> 16;
        return (float)(h >>> 8) * 5.9604645E-8f;
    }

    private static float hash01(int seed, int i) {
        return ParticleRenderer.rand(seed ^ 0x5BD1E995, i);
    }

    static {
        for (int i = 0; i <= 1024; ++i) {
            ParticleRenderer.SIN[i] = (float)Math.sin((double)i * Math.PI * 2.0 / 1024.0);
        }
    }

    static final class ImageSet {
        static final ImageSet EMPTY = new ImageSet(new int[0], new int[0], 1.0f);
        final int[] textures;
        final int[] averages;
        final float[] glowStrength;
        final float scale;

        ImageSet(int[] textures, int[] averages, float scale) {
            this.textures = textures;
            this.averages = averages;
            this.scale = scale;
            this.glowStrength = new float[averages.length];
            for (int i = 0; i < averages.length; ++i) {
                this.glowStrength[i] = ParticleRenderer.glowStrength(averages[i]);
            }
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.particle.EffectRenderer
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.EnumParticleTypes
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.module.particles.HookStatus;
import com.furiah.visuals.module.particles.ParticleTag;
import com.furiah.visuals.module.particles.ParticlesModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public final class ParticleHooks {
    public static final int CRIT_ID = EnumParticleTypes.CRIT.func_179348_c();
    public static final int MAGIC_ID = EnumParticleTypes.CRIT_MAGIC.func_179348_c();
    static final int EMITTER_SEEN = 64;
    static ParticlesModule module;
    private static boolean nextEmitMine;
    private static int pendingEmitter;
    private static int emitterContext;
    private static boolean inMultiplier;
    private static boolean inReplace;
    private static boolean inBypass;
    private static EntityFX spawnResult;
    private static int rng;
    private static boolean seenSpawnHead;
    private static boolean seenSpawnTail;
    private static boolean seenEmitHead;
    private static boolean seenEmitter;
    private static boolean seenDraw;
    private static boolean seenStart;
    private static boolean seenEnd;
    private static boolean seenBypass;
    private static boolean seenPrediction;
    private static boolean seenPacket;
    static final int[] BURSTS;
    static final int[] SPAWNED;
    static final int[] MINE_SPAWNED;

    private ParticleHooks() {
    }

    static boolean active() {
        ParticlesModule m = module;
        return m != null && m.isActive();
    }

    static int kindOf(int particleId) {
        return particleId == CRIT_ID ? 1 : (particleId == MAGIC_ID ? 2 : 0);
    }

    static int kindOf(EnumParticleTypes type) {
        return type == EnumParticleTypes.CRIT ? 1 : (type == EnumParticleTypes.CRIT_MAGIC ? 2 : 0);
    }

    static int nextInt() {
        int x = rng;
        x ^= x << 13;
        x ^= x >>> 17;
        x ^= x << 5;
        rng = x;
        return x;
    }

    static float nextFloat() {
        return (float)(ParticleHooks.nextInt() >>> 8) * 5.9604645E-8f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean spawnHead(EffectRenderer self, int particleId, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, int[] parameters) {
        EntityFX fx;
        int kind;
        if (!seenSpawnHead) {
            seenSpawnHead = true;
            HookStatus.seen("spawnHead");
        }
        if ((kind = ParticleHooks.kindOf(particleId)) == 0 || inReplace) {
            return false;
        }
        ParticlesModule m = module;
        if (m == null || !m.isActive()) {
            return false;
        }
        if (!m.shows(kind)) {
            spawnResult = null;
            return true;
        }
        float amount = m.amount(kind);
        if (amount < 0.999f && ParticleHooks.nextFloat() >= amount) {
            spawnResult = null;
            return true;
        }
        ParticlesModule.Replacement r = m.replacement.get();
        if (r == ParticlesModule.Replacement.NONE) {
            return false;
        }
        inReplace = true;
        try {
            fx = self.func_178927_a(r.particleId(), x, y, z, r.speedX(xSpeed), r.speedY(ySpeed), r.speedZ(zSpeed), r.parameters(parameters));
        }
        finally {
            inReplace = false;
        }
        if (fx != null) {
            ParticleHooks.tag(fx, kind | 8);
        }
        spawnResult = fx;
        return true;
    }

    public static EntityFX takeSpawnResult() {
        EntityFX fx = spawnResult;
        spawnResult = null;
        return fx;
    }

    public static void spawnTail(int particleId, EntityFX fx) {
        if (!seenSpawnTail) {
            seenSpawnTail = true;
            HookStatus.seen("spawnTail");
        }
        if (fx == null || inReplace) {
            return;
        }
        int kind = ParticleHooks.kindOf(particleId);
        if (kind == 0 || !ParticleHooks.active() || ((ParticleTag)fx).getFvTag() != 0) {
            return;
        }
        ParticleHooks.tag(fx, kind);
    }

    private static void tag(EntityFX fx, int bits) {
        int kind;
        ParticleTag t = (ParticleTag)fx;
        int seed = ParticleHooks.nextInt();
        int tag = bits | emitterContext & 4;
        t.setFvTag(tag |= module.pickImage(bits & 3, seed));
        t.setFvSeed(seed);
        t.setFvBorn(GameClock.nanos());
        int n = kind = bits & 3;
        SPAWNED[n] = SPAWNED[n] + 1;
        if ((tag & 4) != 0) {
            int n2 = kind;
            MINE_SPAWNED[n2] = MINE_SPAWNED[n2] + 1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean emitHead(EffectRenderer self, Entity entity, EnumParticleTypes type) {
        int extra;
        if (!seenEmitHead) {
            seenEmitHead = true;
            HookStatus.seen("emitHead");
        }
        boolean mine = nextEmitMine;
        nextEmitMine = false;
        int kind = ParticleHooks.kindOf(type);
        ParticlesModule m = module;
        if (kind == 0 || entity == null || m == null || !m.isActive()) {
            pendingEmitter = 0;
            return false;
        }
        if (!m.shows(kind)) {
            pendingEmitter = 0;
            return true;
        }
        int tag = kind | (mine ? 4 : 0);
        int n = kind;
        BURSTS[n] = BURSTS[n] + 1;
        if (!inMultiplier && (extra = m.multiplier(kind, mine) - 1) > 0) {
            inMultiplier = true;
            try {
                for (int i = 0; i < extra; ++i) {
                    nextEmitMine = mine;
                    self.func_178926_a(entity, type);
                }
            }
            finally {
                inMultiplier = false;
                nextEmitMine = false;
            }
        }
        pendingEmitter = tag;
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void emitterSpawn(Object emitter, World world, EnumParticleTypes type, boolean force, double x, double y, double z, double xOffset, double yOffset, double zOffset, int[] parameters) {
        if (!seenEmitter) {
            seenEmitter = true;
            HookStatus.seen("emitterSpawn");
        }
        int saved = emitterContext;
        if (emitter instanceof ParticleTag) {
            ParticleTag e = (ParticleTag)emitter;
            int tag = e.getFvTag();
            if (tag == 0) {
                tag = pendingEmitter | 0x40;
                pendingEmitter = 0;
                e.setFvTag(tag);
            }
            emitterContext = tag;
        }
        try {
            world.func_175682_a(type, force, x, y, z, xOffset, yOffset, zOffset, parameters);
        }
        finally {
            emitterContext = saved;
        }
    }

    static void emitMine(Entity target, EnumParticleTypes type) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71452_i == null || target == null) {
            return;
        }
        nextEmitMine = true;
        try {
            mc.field_71452_i.func_178926_a(target, type);
        }
        finally {
            nextEmitMine = false;
        }
    }

    public static boolean prediction(Entity target) {
        ParticlesModule m;
        if (!seenPrediction) {
            seenPrediction = true;
            HookStatus.seen("critPrediction");
            HookStatus.seen("sharpPrediction");
        }
        if ((m = module) == null || !m.isActive()) {
            return false;
        }
        if (m.realHitsOnly()) {
            return true;
        }
        nextEmitMine = true;
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void critPacket(EffectRenderer renderer, Entity entity, EnumParticleTypes type) {
        ParticlesModule m;
        if (!seenPacket) {
            seenPacket = true;
            HookStatus.seen("critPacket");
        }
        if ((m = module) == null || !m.isActive() || entity == null) {
            renderer.func_178926_a(entity, type);
            return;
        }
        boolean mine = m.attackedRecently(entity);
        if (mine && m.realHitsOnly()) {
            return;
        }
        nextEmitMine = mine;
        try {
            renderer.func_178926_a(entity, type);
        }
        finally {
            nextEmitMine = false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean bypassSetting(int particleId, boolean ignoreRange, double x, double y, double z, double xOffset, double yOffset, double zOffset, int[] parameters) {
        double dz;
        double dy;
        double dx;
        if (!seenBypass) {
            seenBypass = true;
            HookStatus.seen("bypassSetting");
        }
        if (inBypass || ParticleHooks.kindOf(particleId) == 0) {
            return false;
        }
        ParticlesModule m = module;
        if (m == null || !m.isActive() || !m.ignoreParticleSetting.get()) {
            return false;
        }
        Minecraft mc = Minecraft.func_71410_x();
        Entity view = mc.func_175606_aa();
        if (mc.field_71474_y.field_74362_aa == 0 || view == null || mc.field_71452_i == null) {
            return false;
        }
        if (!ignoreRange && (dx = view.field_70165_t - x) * dx + (dy = view.field_70163_u - y) * dy + (dz = view.field_70161_v - z) * dz > 256.0) {
            spawnResult = null;
            return true;
        }
        inBypass = true;
        try {
            spawnResult = mc.field_71452_i.func_178927_a(particleId, x, y, z, xOffset, yOffset, zOffset, parameters);
        }
        finally {
            inBypass = false;
        }
        return true;
    }

    public static void drawStart(float partialTicks) {
        ParticlesModule m;
        if (!seenStart) {
            seenStart = true;
            HookStatus.seen("drawStart");
        }
        if ((m = module) != null) {
            m.renderer.begin(m, partialTicks);
        }
    }

    public static void drawParticle(EntityFX particle, WorldRenderer wr, Entity entity, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        ParticlesModule m;
        if (!seenDraw) {
            seenDraw = true;
            HookStatus.seen("drawParticle");
        }
        if ((m = module) == null || !m.renderer.isFrameActive() || (((ParticleTag)particle).getFvTag() & 3) == 0) {
            particle.func_180434_a(wr, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
            return;
        }
        m.renderer.draw(particle, wr, entity, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
    }

    public static void drawEnd() {
        ParticlesModule m;
        if (!seenEnd) {
            seenEnd = true;
            HookStatus.seen("drawEnd");
        }
        if ((m = module) != null) {
            m.renderer.end();
        }
    }

    static void reset() {
        nextEmitMine = false;
        pendingEmitter = 0;
        emitterContext = 0;
    }

    static {
        rng = (int)System.nanoTime() | 1;
        BURSTS = new int[3];
        SPAWNED = new int[3];
        MINE_SPAWNED = new int[3];
    }
}


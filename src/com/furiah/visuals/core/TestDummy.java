/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.world.World
 *  net.minecraftforge.client.event.MouseEvent
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.fx.Terrain;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.MouseEvent;

public final class TestDummy {
    static final int ENTITY_ID = -4343;
    private static final UUID PROFILE_ID = UUID.nameUUIDFromBytes("furiahsvisuals:test-dummy".getBytes(StandardCharsets.UTF_8));
    private static final int JUMP_EVERY_TICKS = 40;
    private static EntityOtherPlayerMP dummy;
    private static volatile boolean jumping;
    private static double x;
    private static double y;
    private static double z;
    private static double vx;
    private static double vy;
    private static double vz;
    private static float yaw;
    private static boolean onGround;
    private static boolean sendsGround;
    private static int ticks;
    private static long runUntilMs;
    private static double runCx;
    private static double runCz;
    private static double runRadius;
    private static double runAngle;
    private static boolean runJumps;
    private static final double RUN_SPEED = 0.27999999999999997;
    private static final int RUN_JUMP_EVERY_TICKS = 60;
    private static long respawnAtMs;
    private static final long RESPAWN_MS = 3000L;
    private static long respawnMs;
    private static String name;
    private static double sentX;
    private static double sentY;
    private static double sentZ;
    private static boolean sentOnGround;

    private TestDummy() {
    }

    public static EntityOtherPlayerMP get() {
        Minecraft mc = Minecraft.func_71410_x();
        EntityOtherPlayerMP d = dummy;
        if (d == null || d.field_70128_L || mc.field_71441_e == null || d.field_70170_p != mc.field_71441_e || mc.field_71441_e.func_73045_a(-4343) != d) {
            return null;
        }
        return d;
    }

    public static void setJumping(boolean on) {
        jumping = on;
    }

    public static boolean isJumping() {
        return jumping;
    }

    static void setSendsGround(boolean on) {
        sendsGround = on;
        EntityOtherPlayerMP d = TestDummy.get();
        if (d != null) {
            d.field_70122_E = onGround && sendsGround;
        }
    }

    static void spawn(Minecraft mc) {
        if (TestDummy.place(mc)) {
            FuriahsVisuals.chat("Test dummy spawned. Hit it to try the effects; \u00a7f/furiah dummy remove\u00a77 removes it.");
        }
    }

    public static boolean spawnQuietly(Minecraft mc) {
        return TestDummy.place(mc);
    }

    private static boolean place(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null || mc.field_71441_e == null) {
            return false;
        }
        if (!mc.func_71356_B()) {
            FuriahsVisuals.chat("The test dummy only works in singleplayer.");
            return false;
        }
        TestDummy.remove(mc, false);
        double yawRad = Math.toRadians(p.field_70177_z);
        x = p.field_70165_t - Math.sin(yawRad) * 3.0;
        z = p.field_70161_v + Math.cos(yawRad) * 3.0;
        double ground = Terrain.surfaceAt((World)mc.field_71441_e, x, z, p.field_70163_u, 1.5, 6.0);
        y = Double.isNaN(ground) ? p.field_70163_u : ground;
        yaw = MathHelper.func_76142_g((float)(p.field_70177_z + 180.0f));
        TestDummy.create(mc);
        return true;
    }

    private static void create(Minecraft mc) {
        vz = 0.0;
        vy = 0.0;
        vx = 0.0;
        onGround = true;
        ticks = 0;
        EntityOtherPlayerMP d = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(PROFILE_ID, name));
        d.func_70080_a(x, y, z, yaw, 0.0f);
        d.field_70759_as = d.field_70758_at = yaw;
        d.field_70761_aq = d.field_70760_ar = yaw;
        d.field_70122_E = sendsGround;
        TestDummy.setServerPosition(d);
        sentX = x;
        sentY = y;
        sentZ = z;
        sentOnGround = true;
        mc.field_71441_e.func_73027_a(-4343, (Entity)d);
        dummy = d;
    }

    public static boolean runAround(Minecraft mc, long millis, boolean jumps) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null || mc.field_71441_e == null) {
            return false;
        }
        if (!mc.func_71356_B()) {
            FuriahsVisuals.chat("The test dummy only works in singleplayer.");
            return false;
        }
        if (TestDummy.get() == null && !TestDummy.place(mc)) {
            return false;
        }
        TestDummy.runAround(p.field_70165_t, p.field_70161_v, 4.0, millis, jumps);
        return true;
    }

    static void runAround(double cx, double cz, double radius, long millis, boolean jumps) {
        runCx = cx;
        runCz = cz;
        runRadius = radius;
        runAngle = Math.atan2(x - cx, z - cz);
        runUntilMs = millis == Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(1L, GameClock.millis() + millis);
        runJumps = jumps;
    }

    public static boolean isRunning() {
        return runUntilMs != 0L;
    }

    static void remove(Minecraft mc, boolean tell) {
        boolean wasDead = respawnAtMs != 0L;
        respawnAtMs = 0L;
        runUntilMs = 0L;
        if (dummy != null && mc.field_71441_e != null && mc.field_71441_e.func_73045_a(-4343) == dummy) {
            mc.field_71441_e.func_73028_b(-4343);
            if (tell) {
                FuriahsVisuals.chat("Test dummy removed.");
            }
        } else if (tell) {
            FuriahsVisuals.chat(wasDead ? "Test dummy removed (it will not come back)." : "There is no test dummy.");
        }
        dummy = null;
    }

    static void onWorldChange() {
        dummy = null;
        respawnAtMs = 0L;
        runUntilMs = 0L;
    }

    static void respawnAfterForTest(long ms) {
        respawnMs = ms > 0L ? ms : 3000L;
    }

    static void respawnNowForTest() {
        if (respawnAtMs != 0L) {
            respawnAtMs = Math.max(1L, GameClock.millis());
        }
    }

    static UUID profileId() {
        return PROFILE_ID;
    }

    static void nameForTest(String n) {
        name = n == null || n.isEmpty() ? "Dummy" : n;
    }

    static int ticksForTest() {
        return ticks;
    }

    public static boolean kill(Minecraft mc) {
        EntityOtherPlayerMP d = TestDummy.get();
        if (d == null || respawnAtMs != 0L) {
            return false;
        }
        d.func_70606_j(0.0f);
        vz = 0.0;
        vy = 0.0;
        vx = 0.0;
        respawnAtMs = Math.max(1L, GameClock.millis() + respawnMs);
        return true;
    }

    public static boolean isDead() {
        return respawnAtMs != 0L;
    }

    private static void setServerPosition(EntityOtherPlayerMP d) {
        d.field_70118_ct = MathHelper.func_76128_c((double)(x * 32.0));
        d.field_70117_cu = MathHelper.func_76128_c((double)(y * 32.0));
        d.field_70116_cv = MathHelper.func_76128_c((double)(z * 32.0));
    }

    static void tick(Minecraft mc) {
        boolean moved;
        double ground;
        if (mc.func_147113_T()) {
            return;
        }
        if (respawnAtMs != 0L) {
            if (GameClock.millis() >= respawnAtMs) {
                respawnAtMs = 0L;
                if (mc.func_71356_B() && mc.field_71441_e != null) {
                    if (mc.field_71441_e.func_73045_a(-4343) != null) {
                        mc.field_71441_e.func_73028_b(-4343);
                    }
                    TestDummy.create(mc);
                }
            }
            return;
        }
        EntityOtherPlayerMP d = TestDummy.get();
        if (d == null) {
            dummy = null;
            return;
        }
        if (jumping && onGround && ++ticks % 40 == 0) {
            vy = 0.42;
            onGround = false;
        }
        if (runUntilMs != 0L) {
            if (GameClock.millis() >= runUntilMs) {
                runUntilMs = 0L;
                d.func_70031_b(false);
            } else {
                double tx = runCx + Math.sin(runAngle += 0.27999999999999997 / runRadius) * runRadius;
                double tz = runCz + Math.cos(runAngle) * runRadius;
                double dx = tx - x;
                double dz = tz - z;
                double l = Math.sqrt(dx * dx + dz * dz);
                double step = Math.min(l, 0.44799999999999995);
                vx = l > 1.0E-6 ? dx / l * step : 0.0;
                double d2 = vz = l > 1.0E-6 ? dz / l * step : 0.0;
                if (l > 1.0E-6) {
                    yaw = (float)Math.toDegrees(Math.atan2(-vx, vz));
                    d.func_70034_d(yaw);
                }
                d.func_70031_b(true);
                if (runJumps && onGround && ticks % 60 == 0) {
                    vy = 0.42;
                    onGround = false;
                }
            }
        }
        double previousY = y;
        if (!onGround || vy > 0.0) {
            y += vy;
            vy = (vy - 0.08) * 0.98;
        }
        if (!Double.isNaN(ground = Terrain.surfaceAt((World)mc.field_71441_e, x += vx, z += vz, previousY + 0.05, 0.1, 40.0)) && y <= ground) {
            y = ground;
            vy = 0.0;
            onGround = true;
        } else {
            onGround = false;
        }
        float friction = onGround ? 0.546f : 0.91f;
        vx *= (double)friction;
        vz *= (double)friction;
        if (y < -64.0) {
            TestDummy.remove(mc, false);
            return;
        }
        boolean bl = moved = Math.abs(x - sentX) > 0.001 || Math.abs(y - sentY) > 0.001 || Math.abs(z - sentZ) > 0.001;
        if (moved || onGround != sentOnGround) {
            d.func_180426_a(x, y, z, yaw, 0.0f, 3, false);
            d.field_70122_E = onGround && sendsGround;
            TestDummy.setServerPosition(d);
            sentX = x;
            sentY = y;
            sentZ = z;
            sentOnGround = onGround;
        }
    }

    static void simulateClick(Minecraft mc) {
        EntityOtherPlayerMP d = TestDummy.get();
        if (d != null && mc.field_71439_g != null) {
            TestDummy.hit(mc, d);
        }
    }

    static void place(double px, double py, double pz, float facing) {
        EntityOtherPlayerMP d = TestDummy.get();
        if (d == null) {
            return;
        }
        x = px;
        y = py;
        z = pz;
        yaw = facing;
        vz = 0.0;
        vy = 0.0;
        vx = 0.0;
        onGround = true;
        d.func_70080_a(x, y, z, yaw, 0.0f);
        d.field_70759_as = d.field_70758_at = yaw;
        d.field_70761_aq = d.field_70760_ar = yaw;
        d.func_180426_a(x, y, z, yaw, 0.0f, 1, false);
        TestDummy.setServerPosition(d);
    }

    static boolean onMouse(Minecraft mc, MouseEvent event) {
        if (event.button != 0 || !event.buttonstate || mc.field_71462_r != null || mc.field_71439_g == null) {
            return false;
        }
        EntityOtherPlayerMP d = TestDummy.get();
        MovingObjectPosition over = mc.field_71476_x;
        if (d == null || over == null || over.field_72308_g != d) {
            return false;
        }
        event.setCanceled(true);
        TestDummy.hit(mc, d);
        return true;
    }

    private static void hit(Minecraft mc, EntityOtherPlayerMP d) {
        if (respawnAtMs != 0L) {
            return;
        }
        EntityPlayerSP p = mc.field_71439_g;
        if (!p.field_82175_bq || p.field_110158_av >= 3 || p.field_110158_av < 0) {
            p.field_110158_av = -1;
            p.field_82175_bq = true;
        }
        FuriahsVisuals.instance.onLocalAttack((EntityPlayer)p, (Entity)d);
        if (d.field_70172_ad > d.field_70771_an / 2) {
            return;
        }
        d.field_70172_ad = d.field_70771_an;
        d.field_70738_aO = 10;
        d.field_70737_aN = 10;
        d.field_70739_aP = 0.0f;
        d.field_70721_aZ = 1.5f;
        mc.field_71441_e.func_72980_b(d.field_70165_t, d.field_70163_u, d.field_70161_v, "game.player.hurt", 1.0f, (d.func_70681_au().nextFloat() - d.func_70681_au().nextFloat()) * 0.2f + 1.0f, false);
        double dx = p.field_70165_t - x;
        double dz = p.field_70161_v - z;
        double len = Math.max(1.0E-4, Math.sqrt(dx * dx + dz * dz));
        vx = vx / 2.0 - dx / len * 0.3;
        vz = vz / 2.0 - dz / len * 0.3;
        vy = Math.min(0.36, vy / 2.0 + 0.36);
        if (p.func_70051_ag()) {
            double yawRad = Math.toRadians(p.field_70177_z);
            vx += -Math.sin(yawRad) * 0.35;
            vz += Math.cos(yawRad) * 0.35;
            vy += 0.05;
        }
        onGround = false;
    }

    static {
        sendsGround = true;
        respawnMs = 3000L;
        name = "Dummy";
    }
}


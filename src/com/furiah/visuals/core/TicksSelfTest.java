/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.util.Timer
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.mixin.AccessorMinecraft;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.Timer;

final class TicksSelfTest {
    private static final int X0 = 6000;
    private static final int Z0 = 6000;
    private static final int GROUND = 4;
    private static final long KILL_TIMEOUT_NANOS = 40000000000L;
    private static int titleStep;
    private static int step;
    private static long wall0;
    private static double game0;
    private static double client0;
    private static float effect0;
    private static long killWall;
    private static double killGame;
    private static double fullGame;
    private static double fullWall;

    private TicksSelfTest() {
    }

    private static void report(String line) {
        SelfTest.report("ticks: " + line);
    }

    private static KillEffectsModule kill() {
        return FuriahsVisuals.instance.getKillEffects();
    }

    private static KillFx newest() {
        List<KillFx> list = TicksSelfTest.kill().getEffectsForTest();
        return list.isEmpty() ? null : list.get(list.size() - 1);
    }

    private static Timer timer(Minecraft mc) {
        return mc instanceof AccessorMinecraft ? ((AccessorMinecraft)mc).getFvTimer() : null;
    }

    private static void mark() {
        wall0 = System.nanoTime();
        game0 = GameClock.seconds();
        client0 = ClientClock.seconds();
    }

    private static String moved() {
        return String.format(Locale.ROOT, "in %.2f s of real time the game's clock moved %.2f s and the client's %.2f s", (double)(System.nanoTime() - wall0) / 1.0E9, GameClock.seconds() - game0, ClientClock.seconds() - client0);
    }

    static int title(Minecraft mc) {
        switch (titleStep++) {
            case 0: {
                TicksSelfTest.mark();
                return 40;
            }
            case 1: {
                TicksSelfTest.report("title screen (no world): " + TicksSelfTest.moved() + " (expected about 2.00, 0.00 and 2.00)");
                return -1;
            }
        }
        return -1;
    }

    static int world(Minecraft mc) {
        KillEffectsModule k = TicksSelfTest.kill();
        switch (step++) {
            case 0: {
                for (String id : new String[]{"target_aura", "hit_effect", "landing_impact", "glow", "particles", "dynamic_skies", "ambience"}) {
                    Module m = FuriahsVisuals.instance.getModules().get(id);
                    if (m == null) continue;
                    m.setEnabled(false);
                }
                mc.field_71474_y.field_74319_N = false;
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71474_y.field_74350_i = 120;
                mc.field_71474_y.field_74352_v = false;
                SelfTest.command(mc, "/gamerule sendCommandFeedback false");
                k.resetToDefaults();
                k.setEnabled(true);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %d %.2f 180 12", 6000.5, 4, 6000.5));
                SelfTest.aim(mc, 180.0f, 12.0f);
                TicksSelfTest.report("Minecraft's timer " + (TicksSelfTest.timer(mc) != null ? "reached" : "NOT reached (the client's clock moves once a tick while paused)"));
                return 60;
            }
            case 1: {
                TestDummy.spawnQuietly(mc);
                TestDummy.place(6000.5, 4.0, 5997.5, 0.0f);
                SelfTest.aim(mc, 180.0f, 12.0f);
                TicksSelfTest.mark();
                return 40;
            }
            case 2: {
                TicksSelfTest.report("in the world, at the game's speed: " + TicksSelfTest.moved() + " (expected about 2.00, 2.00 and 2.00)");
                TicksSelfTest.startKill(mc, k);
                return 0;
            }
            case 3: {
                if (k.getActiveEffectCount() > 0 && System.nanoTime() - killWall < 40000000000L) {
                    step = 3;
                    return 0;
                }
                fullGame = GameClock.seconds() - killGame;
                fullWall = (double)(System.nanoTime() - killWall) / 1.0E9;
                TicksSelfTest.report(String.format(Locale.ROOT, "a Test kill at full speed lasted %.2f s of game time and %.2f s of real time", fullGame, fullWall));
                return 5;
            }
            case 4: {
                if (!TicksSelfTest.dummyReady()) {
                    step = 4;
                    return 2;
                }
                TicksSelfTest.startKill(mc, k);
                return 20;
            }
            case 5: {
                mc.func_147108_a(new GuiScreen(){});
                return 2;
            }
            case 6: {
                KillFx fx = TicksSelfTest.newest();
                effect0 = fx == null ? -1.0f : fx.t;
                TicksSelfTest.mark();
                return 40;
            }
            case 7: {
                KillFx fx = TicksSelfTest.newest();
                TicksSelfTest.report(String.format(Locale.ROOT, "paused for a while in the middle (game paused: %s): %s (expected about 2.00, 0.00 and 2.00); the kill effect's own time moved %.3f s (expected 0.000)", mc.func_147113_T(), TicksSelfTest.moved(), Float.valueOf(fx == null || effect0 < 0.0f ? -1.0f : fx.t - effect0)));
                mc.func_147108_a(null);
                return 0;
            }
            case 8: {
                if (k.getActiveEffectCount() > 0 && System.nanoTime() - killWall < 40000000000L) {
                    step = 8;
                    return 0;
                }
                TicksSelfTest.report(String.format(Locale.ROOT, "the paused kill lasted %.2f s of game time (%.2f s at full speed) and %.2f s of real time", GameClock.seconds() - killGame, fullGame, (double)(System.nanoTime() - killWall) / 1.0E9));
                return 5;
            }
            case 9: {
                if (!TicksSelfTest.dummyReady()) {
                    step = 9;
                    return 2;
                }
                if (TicksSelfTest.timer(mc) == null) {
                    TicksSelfTest.report("half speed: skipped (the timer is out of reach)");
                    step = 12;
                    return 0;
                }
                TicksSelfTest.timer((Minecraft)mc).field_74278_d = 0.5f;
                TicksSelfTest.mark();
                return 20;
            }
            case 10: {
                TicksSelfTest.report("the game's timer at half speed (as a replay at 0.5x): " + TicksSelfTest.moved() + " (expected about 2.00, 1.00 and 1.00)");
                TicksSelfTest.startKill(mc, k);
                return 0;
            }
            case 11: {
                if (k.getActiveEffectCount() > 0 && System.nanoTime() - killWall < 40000000000L) {
                    step = 11;
                    return 0;
                }
                double game = GameClock.seconds() - killGame;
                double wall = (double)(System.nanoTime() - killWall) / 1.0E9;
                TicksSelfTest.timer((Minecraft)mc).field_74278_d = 1.0f;
                TicksSelfTest.report(String.format(Locale.ROOT, "at half speed the Test kill lasted %.2f s of game time (%.2f s at full speed) and %.2f s of real time (%.2fx the full speed's)", game, fullGame, wall, fullWall <= 0.0 ? 0.0 : wall / fullWall));
                return 5;
            }
            case 12: {
                TestDummy.remove(mc, false);
                return -1;
            }
        }
        return -1;
    }

    private static void startKill(Minecraft mc, KillEffectsModule k) {
        SelfTest.aim(mc, 180.0f, 12.0f);
        k.testKill(mc, false);
        killWall = System.nanoTime();
        killGame = GameClock.seconds();
    }

    private static boolean dummyReady() {
        return TestDummy.get() != null && !TestDummy.isDead();
    }
}


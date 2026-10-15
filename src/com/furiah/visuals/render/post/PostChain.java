/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.EntityRenderer
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.render.post;

import com.furiah.visuals.asset.AssetSource;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.render.post.PostFrame;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import org.lwjgl.opengl.GL11;

public final class PostChain {
    private static final List<Pass> PASSES = new ArrayList<Pass>();
    private static final List<Pass> BROKEN = new ArrayList<Pass>();
    private static int brokenFiles = -1;
    private static final PostFrame FRAME = new PostFrame();
    private static final int ERROR_CHECKS = 3;
    private static long lastRunMs;
    private static int errorChecks;
    private static float partialTicks;
    private static Boolean handHook;
    private static Boolean hudHook;
    private static Boolean afterHudHook;

    private PostChain() {
    }

    public static void register(Pass pass) {
        if (!PASSES.contains(pass)) {
            PASSES.add(pass);
        }
    }

    public static boolean handHooked() {
        if (handHook == null) {
            handHook = UiHooks.installed("beforeHand", EntityRenderer.class);
        }
        return handHook;
    }

    public static boolean hudHooked() {
        if (hudHook == null) {
            hudHook = UiHooks.installed("beforeHud", EntityRenderer.class);
        }
        return hudHook;
    }

    public static boolean afterHudHooked() {
        if (afterHudHook == null) {
            afterHudHook = UiHooks.installed("afterHud", EntityRenderer.class);
        }
        return afterHudHook;
    }

    public static void beforeHandHook(int pass) {
        if (pass == 2) {
            PostChain.run(Point.BEFORE_HAND);
        }
    }

    public static void beforeHandEvent() {
        if (!PostChain.handHooked() && !Minecraft.func_71410_x().field_71474_y.field_74337_g) {
            PostChain.run(Point.BEFORE_HAND);
        }
    }

    public static void beforeHudHook(float partialTicks) {
        PostChain.afterHand(partialTicks);
        PostChain.run(Point.BEFORE_HUD);
    }

    public static void beforeHudEvent(float partialTicks) {
        if (!PostChain.hudHooked()) {
            PostChain.afterHand(partialTicks);
            PostChain.run(Point.BEFORE_HUD);
        }
    }

    public static void afterHudHook() {
        PostChain.run(Point.AFTER_HUD);
    }

    public static void afterHudEvent() {
        if (!PostChain.afterHudHooked()) {
            PostChain.run(Point.AFTER_HUD);
        }
    }

    private static void afterHand(float pt) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e != null && FuriahsVisuals.instance != null) {
            partialTicks = pt;
            FuriahsVisuals.instance.getModules().afterHand(pt);
        }
    }

    public static float partialTicks() {
        return partialTicks;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void run(Point point) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null || PASSES.isEmpty()) {
            return;
        }
        if (!AssetSource.ready()) {
            return;
        }
        if (brokenFiles != AssetSource.generation()) {
            brokenFiles = AssetSource.generation();
            BROKEN.clear();
        }
        boolean any = false;
        for (int i = 0; i < PASSES.size(); ++i) {
            Pass p = PASSES.get(i);
            if (BROKEN.contains(p) || !p.wants(point)) continue;
            any = true;
            break;
        }
        if (!any) {
            return;
        }
        lastRunMs = System.currentTimeMillis();
        mc.field_71424_I.func_76320_a("furiahsvisuals_post");
        boolean begun = false;
        boolean checkErrors = errorChecks < 3;
        try {
            int i;
            if (checkErrors) {
                for (i = 0; i < 16 && GL11.glGetError() != 0; ++i) {
                }
            }
            if (!(begun = FRAME.begin(mc, point))) {
                return;
            }
            for (i = 0; i < PASSES.size(); ++i) {
                Pass p = PASSES.get(i);
                if (BROKEN.contains(p) || !p.wants(point)) continue;
                mc.field_71424_I.func_76320_a(p.name());
                try {
                    int error;
                    p.run(point, FRAME);
                    if (!checkErrors || (error = GL11.glGetError()) == 0) continue;
                    PostChain.fail(p, point, "OpenGL error " + error, null);
                    continue;
                }
                catch (LinkageError | RuntimeException e) {
                    PostChain.fail(p, point, e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage()), e);
                    continue;
                }
                finally {
                    FRAME.passDone();
                    mc.field_71424_I.func_76319_b();
                }
            }
        }
        finally {
            if (begun) {
                FRAME.end();
                if (checkErrors) {
                    ++errorChecks;
                }
            }
            mc.field_71424_I.func_76319_b();
        }
    }

    private static void fail(Pass p, Point point, String why, Throwable e) {
        if (BROKEN.contains(p)) {
            return;
        }
        BROKEN.add(p);
        if (e != null) {
            FuriahsVisuals.LOG.error("{} failed at {} ({}) and is off until the game restarts", new Object[]{p.name(), point, why, e});
        } else {
            FuriahsVisuals.LOG.error("{} failed at {} ({}) and is off until the game restarts", new Object[]{p.name(), point, why});
        }
        try {
            p.failed(why);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            p.release();
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
    }

    public static boolean broken(Pass pass) {
        return BROKEN.contains(pass);
    }

    public static void repairForTest(Pass pass) {
        BROKEN.remove(pass);
    }

    public static void placeForTest(Pass pass, int index) {
        PASSES.remove(pass);
        if (index >= 0) {
            PASSES.add(Math.min(index, PASSES.size()), pass);
        }
    }

    public static void tick() {
        if (FRAME.allocated() && System.currentTimeMillis() - lastRunMs > 3000L) {
            FRAME.release();
        }
    }

    public static void releaseShared() {
        FRAME.release();
    }

    public static PostFrame frame() {
        return FRAME;
    }

    public static long lastRunMs() {
        return lastRunMs;
    }

    public static String hooksSummary() {
        return (PostChain.handHooked() ? "hand hook" : "hand event") + ", " + (PostChain.hudHooked() ? "HUD hook" : "HUD event") + ", " + (PostChain.afterHudHooked() ? "after-HUD hook" : "after-HUD event");
    }

    public static interface Pass {
        public String name();

        public boolean wants(Point var1);

        public void run(Point var1, PostFrame var2);

        public void failed(String var1);

        public void release();
    }

    public static enum Point {
        BEFORE_HAND,
        BEFORE_HUD,
        AFTER_HUD;

    }
}


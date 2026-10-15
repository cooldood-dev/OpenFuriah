/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.fx.pass;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.pass.PassItem;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FxPasses {
    private static final List<PassItem> ITEMS = new ArrayList<PassItem>();
    private static final List<Clock> CLOCKS = new ArrayList<Clock>();
    private static PassItem[] order = new PassItem[16];
    private static Clock[] orderClocks = new Clock[16];
    private static final Camera CAMERA = new Camera();
    private static final Set<String> REPORTED = new HashSet<String>();
    private static boolean cameraTaken;
    public static Runnable testSubmitter;

    private FxPasses() {
    }

    public static void beginFrame() {
        ITEMS.clear();
        CLOCKS.clear();
        cameraTaken = false;
    }

    public static void submit(PassItem item, Clock clock) {
        if (item != null && item.passes() != 0) {
            ITEMS.add(item);
            CLOCKS.add(clock);
        }
    }

    public static int size() {
        return ITEMS.size();
    }

    public static void solid() {
        if (testSubmitter != null) {
            testSubmitter.run();
        }
        FxPasses.run(FxPass.SOLID);
    }

    public static void translucentAndGlow() {
        try {
            FxPasses.run(FxPass.TRANSLUCENT);
            FxPasses.run(FxPass.GLOW);
        }
        finally {
            ITEMS.clear();
            CLOCKS.clear();
        }
    }

    public static Camera camera() {
        if (!cameraTaken) {
            CAMERA.captureWorld();
            cameraTaken = true;
        }
        return CAMERA;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void run(FxPass pass) {
        int n = FxPasses.gather(pass);
        if (n == 0) {
            return;
        }
        Textures.ensureLoaded();
        RenderState.begin();
        try {
            Vfx.setCamera(FxPasses.camera());
            if (pass == FxPass.TRANSLUCENT) {
                FxPasses.sortFarToNear(n);
            }
            FxPasses.state(pass);
            for (int i = 0; i < n; ++i) {
                PassItem item = order[i];
                long t0 = System.nanoTime();
                try {
                    item.drawPass(pass);
                }
                catch (LinkageError | RuntimeException e) {
                    FxPasses.report(item, pass, e);
                    item.passFailed();
                }
                FxPasses.between(pass);
                Clock c = orderClocks[i];
                if (c != null) {
                    c.nanos += System.nanoTime() - t0;
                }
                FxPasses.order[i] = null;
                FxPasses.orderClocks[i] = null;
            }
        }
        finally {
            RenderState.end();
        }
    }

    private static int gather(FxPass pass) {
        int n = 0;
        int bit = pass.bit();
        for (int i = 0; i < ITEMS.size(); ++i) {
            PassItem item = ITEMS.get(i);
            if ((item.passes() & bit) == 0) continue;
            if (n == order.length) {
                order = Arrays.copyOf(order, n * 2);
                orderClocks = Arrays.copyOf(orderClocks, n * 2);
            }
            FxPasses.order[n] = item;
            FxPasses.orderClocks[n] = CLOCKS.get(i);
            ++n;
        }
        return n;
    }

    private static void sortFarToNear(int n) {
        for (int i = 1; i < n; ++i) {
            PassItem item = order[i];
            Clock clock = orderClocks[i];
            double d = item.passDistanceSq();
            for (int k = i; k > 0 && order[k - 1].passDistanceSq() < d; --k) {
                FxPasses.order[k] = order[k - 1];
                FxPasses.orderClocks[k] = orderClocks[k - 1];
            }
            FxPasses.order[k] = item;
            FxPasses.orderClocks[k] = clock;
        }
    }

    public static void state(FxPass pass) {
        switch (pass) {
            case SOLID: {
                RenderState.translucent(true);
                break;
            }
            case TRANSLUCENT: {
                RenderState.translucent(false);
                break;
            }
            default: {
                RenderState.decal(false);
                RenderState.additive();
            }
        }
    }

    private static void between(FxPass pass) {
        Vfx.flush();
        if (pass == FxPass.GLOW) {
            RenderState.decal(false);
            RenderState.additive();
        } else {
            RenderState.decal(false);
            FxPasses.state(pass);
        }
    }

    public static void drawNow(List<? extends PassItem> items) {
        for (FxPass pass : FxPass.values()) {
            int i;
            int n = 0;
            for (i = 0; i < items.size(); ++i) {
                PassItem item = items.get(i);
                if ((item.passes() & pass.bit()) == 0) continue;
                if (n == order.length) {
                    order = Arrays.copyOf(order, n * 2);
                    orderClocks = Arrays.copyOf(orderClocks, n * 2);
                }
                FxPasses.order[n] = item;
                FxPasses.orderClocks[n] = null;
                ++n;
            }
            if (n == 0) continue;
            if (pass == FxPass.TRANSLUCENT) {
                FxPasses.sortFarToNear(n);
            }
            FxPasses.state(pass);
            for (i = 0; i < n; ++i) {
                try {
                    order[i].drawPass(pass);
                }
                catch (LinkageError | RuntimeException e) {
                    FxPasses.report(order[i], pass, e);
                    order[i].passFailed();
                }
                FxPasses.between(pass);
                FxPasses.order[i] = null;
            }
        }
        RenderState.decal(false);
        RenderState.additive();
    }

    private static void report(PassItem item, FxPass pass, Throwable e) {
        if (REPORTED.add(item.getClass().getName() + ':' + (Object)((Object)pass) + ':' + e.getClass().getName())) {
            FuriahsVisuals.LOG.error("Effect {} failed in the {} pass (further identical errors are not logged)", new Object[]{item.getClass().getSimpleName(), pass, e});
        }
    }

    public static final class Clock {
        public long nanos;

        public float takeMillis() {
            float ms = (float)this.nanos / 1000000.0f;
            this.nanos = 0L;
            return ms;
        }
    }
}


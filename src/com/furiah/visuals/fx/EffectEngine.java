/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 */
package com.furiah.visuals.fx;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.EffectInstance;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Lifecycle;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Vfx;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.World;

public final class EffectEngine<T extends EffectInstance> {
    private final String name;
    private final List<T> live = new ArrayList<T>();
    private final Set<String> reported = new HashSet<String>();
    private int maxTotal = 32;
    private int maxPerEntity = 3;

    public EffectEngine(String name) {
        this.name = name;
    }

    public void setLimits(int maxTotal, int maxPerEntity) {
        this.maxTotal = Math.max(1, maxTotal);
        this.maxPerEntity = Math.max(1, maxPerEntity);
    }

    public int countFor(int entityId) {
        int n = 0;
        for (int i = 0; i < this.live.size(); ++i) {
            if (((EffectInstance)this.live.get((int)i)).entityId != entityId) continue;
            ++n;
        }
        return n;
    }

    public boolean isRunning(int entityId, Lifecycle lifecycle) {
        for (int i = 0; i < this.live.size(); ++i) {
            EffectInstance fx = (EffectInstance)this.live.get(i);
            if (fx.entityId != entityId || fx.lifecycle != lifecycle) continue;
            return true;
        }
        return false;
    }

    public boolean hasRoom(int entityId) {
        return this.live.size() < this.maxTotal && (entityId < 0 || this.countFor(entityId) < this.maxPerEntity);
    }

    public boolean add(T fx) {
        if (!this.hasRoom(((EffectInstance)fx).entityId)) {
            return false;
        }
        try {
            ((EffectInstance)fx).start();
        }
        catch (LinkageError | RuntimeException e) {
            this.report(fx, "start", e);
            return false;
        }
        this.live.add(fx);
        return true;
    }

    public void update(float dt, float partialTicks, World world) {
        for (int i = this.live.size() - 1; i >= 0; --i) {
            EffectInstance fx = (EffectInstance)this.live.get(i);
            fx.anchor.update(partialTicks, world);
            fx.update(dt);
            if (!fx.isFinished()) continue;
            this.live.remove(i);
            try {
                fx.finished();
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(fx, "finish", e);
            }
        }
    }

    public void render(FxFrame f) {
        for (int i = 0; i < this.live.size(); ++i) {
            EffectInstance fx = (EffectInstance)this.live.get(i);
            try {
                fx.render(f);
            }
            catch (LinkageError | RuntimeException e) {
                this.report(fx, "render", e);
                fx.age = fx.life;
            }
            Vfx.flush();
            RenderState.decal(false);
            RenderState.additive();
        }
    }

    private void report(T fx, String what, Throwable e) {
        if (this.reported.add(fx.getClass().getName() + ':' + what + ':' + e.getClass().getName())) {
            FuriahsVisuals.LOG.error("{} effect {} failed during {} (further identical errors are not logged)", new Object[]{this.name, fx.getClass().getSimpleName(), what, e});
        }
    }

    public List<T> list() {
        return this.live;
    }

    public int size() {
        return this.live.size();
    }

    public boolean isEmpty() {
        return this.live.isEmpty();
    }

    public void clear() {
        this.live.clear();
    }
}


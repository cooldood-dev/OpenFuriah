/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.client.network.NetworkPlayerInfo
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public final class HitConfirmer {
    private static final long CONFIRM_WINDOW_NANOS = 400000000L;
    private final List<Attack> pending = new ArrayList<Attack>();
    private final Map<Integer, Integer> seenHurt = new HashMap<Integer, Integer>();
    private final List<Listener> listeners = new ArrayList<Listener>();
    private Attack last;

    public void addListener(Listener listener) {
        this.listeners.add(listener);
    }

    Attack attack(Entity target) {
        if (!(target instanceof EntityLivingBase)) {
            this.last = null;
            return null;
        }
        int id = target.func_145782_y();
        if (!this.seenHurt.containsKey(id)) {
            this.seenHurt.put(id, ((EntityLivingBase)target).field_70737_aN);
        }
        this.last = new Attack(target, GameClock.nanos());
        this.pending.add(this.last);
        return this.last;
    }

    public Attack lastAttack() {
        return this.last;
    }

    public boolean isPending(Attack attack) {
        return this.pending.contains(attack);
    }

    void tick(Minecraft mc) {
        if (this.pending.isEmpty()) {
            this.seenHurt.clear();
            return;
        }
        WorldClient world = mc.field_71441_e;
        long now = GameClock.nanos();
        long ping = HitConfirmer.ping(mc);
        long window = 400000000L + Math.min(600L, ping) * 1000000L;
        Iterator<Map.Entry<Integer, Integer>> it = this.seenHurt.entrySet().iterator();
        while (it.hasNext()) {
            Entity e;
            Map.Entry<Integer, Integer> entry = it.next();
            int id = entry.getKey();
            Entity entity = e = world == null ? null : world.func_73045_a(id);
            if (!(e instanceof EntityLivingBase)) {
                this.drop(id);
                it.remove();
                continue;
            }
            int hurt = ((EntityLivingBase)e).field_70737_aN;
            if (hurt > entry.getValue()) {
                this.confirm(id, now, ping);
            }
            entry.setValue(hurt);
        }
        for (int i = this.pending.size() - 1; i >= 0; --i) {
            if (now - this.pending.get((int)i).nanos <= window) continue;
            this.pending.remove(i);
        }
        Iterator<Integer> it2 = this.seenHurt.keySet().iterator();
        while (it2.hasNext()) {
            int id = it2.next();
            boolean any = false;
            for (int i = 0; i < this.pending.size() && !any; ++i) {
                any = this.pending.get((int)i).targetId == id;
            }
            if (any) continue;
            it2.remove();
        }
    }

    private void confirm(int id, long now, long pingMs) {
        int i;
        long expected = now - pingMs * 1000000L;
        Attack best = null;
        for (i = 0; i < this.pending.size(); ++i) {
            Attack a = this.pending.get(i);
            if (a.targetId != id || best != null && Math.abs(a.nanos - expected) >= Math.abs(best.nanos - expected)) continue;
            best = a;
        }
        if (best == null) {
            return;
        }
        this.drop(id);
        for (i = 0; i < this.listeners.size(); ++i) {
            try {
                this.listeners.get(i).onConfirmedHit(best);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                FuriahsVisuals.LOG.error("A confirmed-hit listener failed", e);
            }
        }
    }

    private void drop(int id) {
        for (int i = this.pending.size() - 1; i >= 0; --i) {
            if (this.pending.get((int)i).targetId != id) continue;
            this.pending.remove(i);
        }
    }

    void clear() {
        this.pending.clear();
        this.seenHurt.clear();
        this.last = null;
    }

    private static long ping(Minecraft mc) {
        if (mc.func_147114_u() == null || mc.field_71439_g == null) {
            return 0L;
        }
        NetworkPlayerInfo info = mc.func_147114_u().func_175102_a(mc.field_71439_g.func_110124_au());
        return info == null ? 0L : (long)Math.max(0, Math.min(1000, info.func_178853_c()));
    }

    public static interface Listener {
        public void onConfirmedHit(Attack var1);
    }

    public static final class Attack {
        public final Entity target;
        public final int targetId;
        public final long nanos;

        Attack(Entity target, long nanos) {
            this.target = target;
            this.targetId = target.func_145782_y();
            this.nanos = nanos;
        }
    }
}


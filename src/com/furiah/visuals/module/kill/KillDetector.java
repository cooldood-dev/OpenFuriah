/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.world.World
 */
package com.furiah.visuals.module.kill;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.HitConfirmer;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitMeasurer;
import com.furiah.visuals.module.kill.KillContext;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillPatternSetting;
import com.furiah.visuals.render.BodyProxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

final class KillDetector {
    private static final long DEDUPE_NANOS = 3000000000L;
    private static final long VANISH_WINDOW_NANOS = 1000000000L;
    private static final int HISTORY = 40;
    private static final int SNAPSHOTS = 4;
    private static final int SNAPSHOT_EVERY = 10;
    private static final double JUMP = 8.0;
    static final double MAX_DISTANCE = 48.0;
    private final KillEffectsModule module;
    private final HitMeasurer measurer = new HitMeasurer();
    private final Map<HitConfirmer.Attack, HitContext> waiting = new IdentityHashMap<HitConfirmer.Attack, HitContext>();
    private final Map<UUID, Hit> hits = new HashMap<UUID, Hit>();
    private final Map<UUID, Track> tracks = new HashMap<UUID, Track>();
    private final Map<String, Long> recent = new HashMap<String, Long>();
    private long lastTickNanos;
    private List<Pattern> patterns = new ArrayList<Pattern>();
    private int patternsVersion = -1;
    private String patternsName = "";
    String lastSkip = "";
    String lastChatMatch = "";

    KillDetector(KillEffectsModule module) {
        this.module = module;
        FuriahsVisuals.instance.getHitConfirmer().addListener(new HitConfirmer.Listener(){

            @Override
            public void onConfirmedHit(HitConfirmer.Attack attack) {
                KillDetector.this.confirmed(attack);
            }
        });
    }

    void onAttack(Minecraft mc, EntityPlayerSP me, Entity target) {
        if (!(target instanceof EntityPlayer) || target == me) {
            return;
        }
        HitConfirmer.Attack attack = FuriahsVisuals.instance.getHitConfirmer().lastAttack();
        if (attack != null && attack.target == target) {
            this.waiting.put(attack, this.measurer.measure(mc, me, target, GameClock.nanos()));
        }
    }

    private void confirmed(HitConfirmer.Attack attack) {
        if (!this.module.isEnabled()) {
            return;
        }
        HitContext ctx = this.waiting.remove(attack);
        Iterator<HitConfirmer.Attack> it = this.waiting.keySet().iterator();
        while (it.hasNext()) {
            if (it.next().targetId != attack.targetId) continue;
            it.remove();
        }
        if (attack.target instanceof EntityPlayer && ctx != null) {
            this.credit((EntityPlayer)attack.target, ctx, GameClock.nanos());
        }
    }

    void credit(EntityPlayer target, HitContext ctx, long nanos) {
        Hit h = this.hits.get(target.func_110124_au());
        if (h == null) {
            h = new Hit();
            this.hits.put(target.func_110124_au(), h);
        }
        h.nanos = nanos;
        h.ctx = ctx;
        this.module.prefetchSkin(target);
    }

    HitMeasurer measurer() {
        return this.measurer;
    }

    private Hit creditFor(UUID id, long now) {
        Hit h;
        Hit hit = h = id == null ? null : this.hits.get(id);
        if (h == null) {
            return null;
        }
        long window = (long)((double)this.module.credit.getFloat() * 1.0E9);
        return now - h.nanos <= window ? h : null;
    }

    void tick(Minecraft mc) {
        long now;
        EntityPlayerSP me = mc.field_71439_g;
        if (me == null || mc.field_71441_e == null) {
            return;
        }
        this.lastTickNanos = now = Math.max(GameClock.nanos(), this.lastTickNanos + 1L);
        this.measurer.recordLook(me, now);
        for (Track t : this.tracks.values()) {
            ++t.missing;
        }
        List players = mc.field_71441_e.field_73010_i;
        double range = 64.0;
        for (int i = 0; i < players.size(); ++i) {
            EntityPlayer p = (EntityPlayer)players.get(i);
            if (p == me || p.func_70068_e((Entity)me) > range * range) continue;
            Track t = this.tracks.get(p.func_110124_au());
            if (t == null) {
                t = new Track(p.func_110124_au());
                this.tracks.put(p.func_110124_au(), t);
            }
            boolean dead = p.func_110143_aJ() <= 0.0f || p.field_70725_aQ > 0;
            boolean spectator = p.func_175149_v();
            if (dead && !t.dead && this.module.detectDeath.get()) {
                this.candidate(mc, p, t, "death", p.field_70165_t, p.field_70163_u, p.field_70161_v, null, now);
            }
            if (!dead && this.module.detectVanish.get()) {
                double dz;
                double dy;
                double dx;
                if (p.func_82150_aj() && !t.invisible) {
                    this.vanished(mc, t, p, now, "invisible");
                } else if (spectator && !t.spectator) {
                    this.vanished(mc, t, p, now, "spectator");
                } else if (t.filled > 0 && t.missing == 1 && (dx = p.field_70165_t - t.x[t.head]) * dx + (dy = p.field_70163_u - t.y[t.head]) * dy + (dz = p.field_70161_v - t.z[t.head]) * dz > 64.0) {
                    this.vanished(mc, t, p, now, "teleported");
                }
            }
            t.dead = dead;
            t.invisible = p.func_82150_aj();
            t.spectator = spectator;
            t.name = p.func_70005_c_();
            t.entity = p;
            t.missing = 0;
            t.record(p, now);
        }
        Iterator<Map.Entry<UUID, Track>> it = this.tracks.entrySet().iterator();
        while (it.hasNext()) {
            Track t = it.next().getValue();
            if (t.missing == 1 && !t.dead && this.module.detectVanish.get() && t.entity != null && t.entity.field_70128_L) {
                this.vanished(mc, t, t.entity, now, "removed");
            }
            if (t.missing <= 50) continue;
            it.remove();
        }
        long keep = (long)((double)this.module.credit.getFloat() * 1.0E9) + 1000000000L;
        Iterator<Object> it2 = this.hits.values().iterator();
        while (it2.hasNext()) {
            if (now - it2.next().nanos <= keep) continue;
            it2.remove();
        }
        it2 = this.recent.values().iterator();
        while (it2.hasNext()) {
            if (now - (Long)it2.next() <= 3000000000L) continue;
            it2.remove();
        }
        if (!this.waiting.isEmpty()) {
            HitConfirmer confirmer = FuriahsVisuals.instance.getHitConfirmer();
            Iterator<HitConfirmer.Attack> it3 = this.waiting.keySet().iterator();
            while (it3.hasNext()) {
                if (confirmer.isPending(it3.next())) continue;
                it3.remove();
            }
        }
    }

    private void vanished(Minecraft mc, Track t, EntityPlayer p, long now, String how) {
        Hit h = this.hits.get(t.id);
        if (h == null || now - h.nanos > 1000000000L || t.filled == 0) {
            return;
        }
        float lastHealth = t.health[t.head];
        float limit = this.module.vanishHealth.getFloat() * 2.0f;
        if (lastHealth > limit) {
            this.lastSkip = t.name + " vanished (" + how + ") at " + KillDetector.fmt(lastHealth / 2.0f) + " hearts: not a kill";
            return;
        }
        int at = t.head;
        this.candidate(mc, p, t, "vanished", t.x[at], t.y[at], t.z[at], t.snapshotBefore(now), now);
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.1f", Float.valueOf(v));
    }

    void onChat(Minecraft mc, String text) {
        if (!this.module.detectChat.get() || mc.field_71439_g == null || text == null) {
            return;
        }
        String clean = EnumChatFormatting.func_110646_a((String)text);
        if (clean == null || clean.isEmpty()) {
            return;
        }
        String me = mc.field_71439_g.func_70005_c_();
        this.compile(me);
        for (int i = 0; i < this.patterns.size(); ++i) {
            String victim;
            Matcher m = this.patterns.get(i).matcher(clean);
            if (!m.find() || (victim = m.group(1)).equalsIgnoreCase(me)) continue;
            this.lastChatMatch = clean;
            this.chatKill(mc, victim, GameClock.nanos());
            return;
        }
    }

    private void compile(String me) {
        int v = this.module.chatPatterns.version();
        if (v == this.patternsVersion && me.equals(this.patternsName)) {
            return;
        }
        this.patternsVersion = v;
        this.patternsName = me;
        ArrayList<Pattern> out = new ArrayList<Pattern>();
        for (String s : this.module.chatPatterns.get()) {
            Pattern p = KillDetector.toRegex(s, me);
            if (p == null) continue;
            out.add(p);
        }
        this.patterns = out;
    }

    static Pattern toRegex(String pattern, String me) {
        if (pattern == null || KillPatternSetting.problem(pattern) != null) {
            return null;
        }
        String p = pattern.trim();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < p.length()) {
            if (p.startsWith("{me}", i)) {
                sb.append("(?<![A-Za-z0-9_])").append(Pattern.quote(me)).append("(?![A-Za-z0-9_])");
                i += 4;
                continue;
            }
            if (p.startsWith("{victim}", i)) {
                sb.append("(?<![A-Za-z0-9_])([A-Za-z0-9_]{1,16})(?![A-Za-z0-9_])");
                i += 8;
                continue;
            }
            if (p.charAt(i) == '*') {
                sb.append(".*?");
                ++i;
                continue;
            }
            int next = p.length();
            int a = p.indexOf("{me}", i);
            int b = p.indexOf("{victim}", i);
            int c = p.indexOf(42, i);
            if (a >= 0) {
                next = Math.min(next, a);
            }
            if (b >= 0) {
                next = Math.min(next, b);
            }
            if (c >= 0) {
                next = Math.min(next, c);
            }
            sb.append(Pattern.quote(p.substring(i, next)));
            i = next;
        }
        try {
            return Pattern.compile(sb.toString(), 2);
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private void chatKill(Minecraft mc, String victim, long now) {
        Track t = null;
        for (Track c : this.tracks.values()) {
            if (c.name == null || !c.name.equalsIgnoreCase(victim)) continue;
            t = c;
            break;
        }
        if (t == null || t.entity == null || t.filled == 0) {
            this.lastSkip = "chat kill of " + victim + ": not seen nearby";
            return;
        }
        int at = t.lastBeforeJump();
        BodyProxy.Snapshot body = at == t.head && !t.dead ? null : t.snapshotBefore(t.time[at]);
        this.candidate(mc, t.entity, t, "chat", t.x[at], t.y[at], t.z[at], body, now);
    }

    private void candidate(Minecraft mc, EntityPlayer p, Track t, String method, double x, double y, double z, BodyProxy.Snapshot body, long now) {
        boolean mine;
        EntityPlayerSP me = mc.field_71439_g;
        String name = t.name != null ? t.name : p.func_70005_c_();
        Hit hit = this.creditFor(t.id, now);
        boolean chat = "chat".equals(method);
        boolean bl = mine = hit != null || chat;
        if (!mine && this.module.showFor.get() != KillEffectsModule.ShowFor.EVERY_DEATH) {
            this.lastSkip = method + " of " + name + ": not your kill";
            return;
        }
        String key = t.id != null ? t.id.toString() : name.toLowerCase(Locale.ROOT);
        Long last = this.recent.get(key);
        if (last != null && now - last < 3000000000L) {
            this.lastSkip = method + " of " + name + ": already played";
            return;
        }
        double dx = x - me.field_70165_t;
        double dy = y - me.field_70163_u;
        double dz = z - me.field_70161_v;
        if (dx * dx + dy * dy + dz * dz > 2304.0) {
            this.lastSkip = method + " of " + name + ": too far away";
            return;
        }
        if (y < 0.0) {
            this.lastSkip = method + " of " + name + ": into the void";
            return;
        }
        this.recent.put(key, now);
        KillContext ctx = new KillContext();
        if (body != null) {
            ctx.body.copy(body);
        } else {
            ctx.body.capture(p, 1.0f);
        }
        double sneak = ctx.body.pose.sneaking && body == null ? -0.125 : 0.0;
        ctx.body.pose.x = x;
        ctx.body.pose.y = y + (body == null ? sneak : ctx.body.pose.y - body.pose.y);
        ctx.body.pose.z = z;
        ctx.body.pose.deathAngle = 0.0f;
        if (body != null || chat || "vanished".equals(method)) {
            ctx.body.vz = 0.0;
            ctx.body.vy = 0.0;
            ctx.body.vx = 0.0;
        } else {
            double v = Math.sqrt(ctx.body.vx * ctx.body.vx + ctx.body.vy * ctx.body.vy + ctx.body.vz * ctx.body.vz);
            if (v > 12.0) {
                ctx.body.vx *= 12.0 / v;
                ctx.body.vy *= 12.0 / v;
                ctx.body.vz *= 12.0 / v;
            }
        }
        ctx.feetX = x;
        ctx.feetY = y;
        ctx.feetZ = z;
        ctx.victimName = name;
        ctx.method = method;
        ctx.mine = mine;
        ctx.time = now;
        double ground = Terrain.surfaceAt((World)mc.field_71441_e, x, z, y + 0.5, 1.5, 8.0);
        double d = ctx.groundY = Double.isNaN(ground) ? y : ground;
        if (hit != null && hit.ctx != null) {
            HitContext h = hit.ctx;
            ctx.impactX = x + h.offX;
            ctx.impactY = y + h.offY;
            ctx.impactZ = z + h.offZ;
            ctx.dirX = h.dirX;
            ctx.dirY = h.dirY;
            ctx.dirZ = h.dirZ;
            ctx.swipeX = h.swipeX;
            ctx.swipeY = h.swipeY;
            ctx.swipeZ = h.swipeZ;
            ctx.crit = h.crit;
            ctx.hitTime = hit.nanos;
        } else {
            KillDetector.fromViewer(ctx, me.field_70165_t, me.field_70163_u + (double)me.func_70047_e(), me.field_70161_v);
        }
        this.lastSkip = "";
        this.module.onKill(ctx, p);
    }

    static void fromViewer(KillContext ctx, double ex, double ey, double ez) {
        double cx = ctx.feetX - ex;
        double cy = ctx.feetY + 1.1 - ey;
        double cz = ctx.feetZ - ez;
        double len = Math.sqrt(cx * cx + cy * cy + cz * cz);
        if (len < 1.0E-4) {
            cx = 0.0;
            cy = 0.0;
            cz = 1.0;
            len = 1.0;
        }
        ctx.dirX = cx / len;
        ctx.dirY = cy / len;
        ctx.dirZ = cz / len;
        double hl = Math.sqrt(ctx.dirX * ctx.dirX + ctx.dirZ * ctx.dirZ);
        double hx = hl < 1.0E-4 ? 0.0 : ctx.dirX / hl;
        double hz = hl < 1.0E-4 ? 1.0 : ctx.dirZ / hl;
        ctx.impactX = ctx.feetX - hx * 0.3;
        ctx.impactY = ctx.feetY + 1.1;
        ctx.impactZ = ctx.feetZ - hz * 0.3;
        ctx.swipeX = -hz;
        ctx.swipeY = 0.0;
        ctx.swipeZ = hx;
    }

    void clear() {
        this.waiting.clear();
        this.hits.clear();
        this.tracks.clear();
        this.recent.clear();
    }

    static final class Hit {
        long nanos;
        HitContext ctx;

        Hit() {
        }
    }

    static final class Track {
        final UUID id;
        String name;
        EntityPlayer entity;
        final double[] x = new double[40];
        final double[] y = new double[40];
        final double[] z = new double[40];
        final float[] health = new float[40];
        final long[] time = new long[40];
        int head = -1;
        int filled;
        final BodyProxy.Snapshot[] snaps = new BodyProxy.Snapshot[4];
        final long[] snapTime = new long[4];
        int snapHead = -1;
        int ticks;
        boolean dead;
        boolean invisible;
        boolean spectator;
        int missing;

        Track(UUID id) {
            this.id = id;
            for (int i = 0; i < 4; ++i) {
                this.snaps[i] = new BodyProxy.Snapshot();
            }
        }

        void record(EntityPlayer p, long now) {
            this.head = (this.head + 1) % 40;
            this.x[this.head] = p.field_70165_t;
            this.y[this.head] = p.field_70163_u;
            this.z[this.head] = p.field_70161_v;
            this.health[this.head] = p.func_110143_aJ();
            this.time[this.head] = now;
            if (this.filled < 40) {
                ++this.filled;
            }
            if (this.ticks++ % 10 == 0 && p.func_110143_aJ() > 0.0f && !p.func_82150_aj() && p.field_70725_aQ == 0) {
                this.snapHead = (this.snapHead + 1) % 4;
                this.snaps[this.snapHead].capture(p, 1.0f);
                this.snapTime[this.snapHead] = now;
            }
        }

        int lastBeforeJump() {
            int k = 0;
            while (k + 1 < this.filled) {
                int i = (this.head - k + 40) % 40;
                int j = (i - 1 + 40) % 40;
                double dx = this.x[i] - this.x[j];
                double dy = this.y[i] - this.y[j];
                double dz = this.z[i] - this.z[j];
                if (dx * dx + dy * dy + dz * dz > 64.0) {
                    return j;
                }
                ++k;
            }
            return this.head;
        }

        BodyProxy.Snapshot snapshotBefore(long nanos) {
            BodyProxy.Snapshot best = null;
            long bestTime = Long.MIN_VALUE;
            for (int i = 0; i < 4; ++i) {
                if (!this.snaps[i].valid || this.snapTime[i] > nanos || this.snapTime[i] <= bestTime) continue;
                best = this.snaps[i];
                bestTime = this.snapTime[i];
            }
            return best;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.audio.ISound
 *  net.minecraft.client.audio.ISound$AttenuationType
 *  net.minecraft.client.audio.MovingSound
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.asset.AssetSounds;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.weapons.Engine;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.SoundSettings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

final class ChainsawSound {
    private static final ResourceLocation IDLE = ChainsawSound.sound("chainsaw_idle");
    private static final ResourceLocation FULL = ChainsawSound.sound("chainsaw_full");
    private static final ResourceLocation START = ChainsawSound.sound("chainsaw_start");
    private static final ResourceLocation PULL = ChainsawSound.sound("chainsaw_pull");
    private static final ResourceLocation STOP = ChainsawSound.sound("chainsaw_stop");
    private static final ResourceLocation BITE = ChainsawSound.sound("chainsaw_bite");
    private static final ResourceLocation OTHERS = ChainsawSound.sound("chainsaw_others");
    private static final int START_TICKS = 15;
    private static final int PULL_TICKS = 30;
    private static final int STOP_TICKS = 6;
    private static final int BITE_TICKS = 7;
    private static final int MAX_OTHERS = 3;
    private static final double OTHERS_RANGE = 16.0;
    private final WeaponsModule module;
    private Voice idle;
    private Voice full;
    private Voice shot;
    private int ticks;
    private int shotUntil;
    private WorldClient world;
    private boolean wasRunning;
    private float lastVolume;
    private Engine demo;
    private int demoTicks;
    private float demoVolume;
    private final Map<EntityPlayer, Voice> others = new HashMap<EntityPlayer, Voice>();
    private final Map<EntityPlayer, float[]> otherThrottle = new HashMap<EntityPlayer, float[]>();

    private static ResourceLocation sound(String name) {
        return AssetSounds.event(name);
    }

    ChainsawSound(WeaponsModule module) {
        this.module = module;
    }

    private static float volume(WeaponSettings s) {
        SoundSettings ss = ModSounds.settings();
        if (s == null || s.sound == null || !s.sound.get() || ss == null || ss.mute.get()) {
            return 0.0f;
        }
        return s.soundVolume.getFloat() / 100.0f * ss.volume.getFloat() / 100.0f;
    }

    void tick(Minecraft mc) {
        boolean idleOn;
        float vol;
        Engine e;
        ++this.ticks;
        EntityPlayerSP p = mc.field_71439_g;
        if (mc.field_71441_e != this.world) {
            this.world = mc.field_71441_e;
            this.stopAll();
        }
        if (p == null || mc.field_71441_e == null || !this.module.isEnabled() || p.field_70128_L || p.func_110143_aJ() <= 0.0f) {
            this.stopAll();
            return;
        }
        if (this.demo != null) {
            this.stepDemo();
            e = this.demo;
            vol = this.demoVolume;
            idleOn = true;
        } else {
            ViewModels.Hand hand = this.module.activeHand();
            e = hand != null && hand.def != null && hand.def.engine ? hand.engine : null;
            WeaponSettings s = e == null ? null : this.module.settingsOf(hand.def);
            vol = ChainsawSound.volume(s);
            boolean bl = idleOn = s != null && s.soundIdle != null && s.soundIdle.get();
        }
        if (e == null) {
            this.stopLoops();
            if (this.wasRunning) {
                this.oneShot(STOP, this.lastVolume * 0.9f, 1.0f, 6);
            }
            this.wasRunning = false;
        } else {
            if (e.cut) {
                e.cut = false;
                this.stopLoops();
                if (vol > 0.0f) {
                    this.oneShot(STOP, vol * 0.9f, 1.0f, 6);
                }
            }
            if (e.started) {
                e.started = false;
                if (vol > 0.0f) {
                    this.oneShot(START, vol, 1.0f, 15);
                }
            }
            if (e.running && vol > 0.0f) {
                float thr = e.throttle;
                float idleVol = idleOn ? vol * 0.8f * (1.0f - thr) * e.idleShare() : 0.0f;
                float fullVol = vol * thr;
                if (this.ticks < this.shotUntil) {
                    if (idleVol >= fullVol) {
                        fullVol = 0.0f;
                    } else {
                        idleVol = 0.0f;
                    }
                }
                this.idle = this.keep(this.idle, IDLE, idleVol, 0.92f + 0.22f * thr);
                this.full = this.keep(this.full, FULL, fullVol, 0.86f + 0.16f * thr);
            } else {
                this.stopLoops();
            }
            this.wasRunning = this.idle != null || this.full != null;
            this.lastVolume = vol;
        }
        this.tickOthers(mc, p);
    }

    private Voice keep(Voice v, ResourceLocation location, float volume, float pitch) {
        if (volume <= 0.002f) {
            if (v != null) {
                v.end();
            }
            return null;
        }
        if (v == null || v.func_147667_k() || this.ticks - v.started > 10 && !Minecraft.func_71410_x().func_147118_V().func_147692_c((ISound)v)) {
            if (v != null) {
                v.end();
            }
            v = new Voice(location, true, null, volume, pitch, this.ticks);
            ChainsawSound.play(v, pitch, volume);
        }
        v.targetVolume = volume;
        v.targetPitch = pitch;
        return v;
    }

    private void oneShot(ResourceLocation location, float volume, float pitch, int length) {
        if (this.shot != null) {
            this.shot.end();
        }
        this.shot = new Voice(location, false, null, volume, pitch, this.ticks);
        ChainsawSound.play(this.shot, pitch, volume);
        this.shotUntil = this.ticks + length;
    }

    private static void play(Voice v, float pitch, float volume) {
        ModSounds.noteForTest(v.func_147650_b().func_110623_a(), pitch, volume);
        if (!AssetSounds.ensure()) {
            return;
        }
        try {
            Minecraft.func_71410_x().func_147118_V().func_147682_a((ISound)v);
        }
        catch (RuntimeException ex) {
            FuriahsVisuals.LOG.debug("Could not play {}", new Object[]{v.func_147650_b(), ex});
        }
    }

    void pull() {
        float vol;
        ViewModels.Hand hand = this.module.activeHand();
        float f = vol = hand == null || hand.def == null || !hand.def.engine ? 0.0f : ChainsawSound.volume(this.module.settingsOf(hand.def));
        if (vol > 0.0f) {
            this.oneShot(PULL, vol, 1.0f, 30);
        }
    }

    void bite() {
        ViewModels.Hand hand = this.module.activeHand();
        if (hand == null || hand.def == null || !hand.def.engine || !hand.engine.running) {
            return;
        }
        WeaponSettings s = this.module.settingsOf(hand.def);
        float vol = ChainsawSound.volume(s);
        if (vol > 0.0f && s.soundBite != null && s.soundBite.get()) {
            this.oneShot(BITE, vol, 0.97f + (float)Math.random() * 0.06f, 7);
        }
    }

    void preview(WeaponSettings s) {
        SoundSettings ss = ModSounds.settings();
        if (ss == null || ss.mute.get() || s.soundVolume == null) {
            return;
        }
        this.stopLoops();
        this.demo = new Engine();
        this.demo.draw();
        this.demoTicks = 0;
        this.demoVolume = s.soundVolume.getFloat() / 100.0f * ss.volume.getFloat() / 100.0f;
    }

    private void stepDemo() {
        ++this.demoTicks;
        if (this.demoTicks == 22 || this.demoTicks == 27 || this.demoTicks == 31) {
            this.demo.rev();
        }
        if (this.demoTicks == 58) {
            this.demo.stop();
        }
        this.demo.update(0.05f, false);
        if (this.demoTicks > 64) {
            this.demo = null;
        }
    }

    boolean demoPlaying() {
        return this.demo != null;
    }

    int playingForTest() {
        int n = 0;
        for (Voice v : new Voice[]{this.idle, this.full, this.shot}) {
            if (v == null || !Minecraft.func_71410_x().func_147118_V().func_147692_c((ISound)v)) continue;
            ++n;
        }
        return n;
    }

    private void tickOthers(Minecraft mc, EntityPlayerSP me) {
        WeaponDef chainsaw = this.module.library.get("chainsaw");
        WeaponSettings s = chainsaw == null ? null : this.module.settingsOf(chainsaw);
        float vol = s == null || s.soundOthers == null || !s.soundOthers.get() || !this.module.otherPlayers.get() ? 0.0f : ChainsawSound.volume(s);
        ArrayList<EntityPlayer> near = new ArrayList<EntityPlayer>();
        if (vol > 0.0f) {
            for (EntityPlayer p : mc.field_71441_e.field_73010_i) {
                WeaponDef d;
                if (p == me || p.field_70128_L || (double)p.func_70032_d((Entity)me) > 16.0 || (d = this.module.thirdPerson().weaponOf((Entity)p)) == null || !d.engine) continue;
                near.add(p);
            }
            EntityPlayerSP self = me;
            Collections.sort(near, new Comparator<EntityPlayer>((EntityPlayer)self){
                final /* synthetic */ EntityPlayer val$self;
                {
                    this.val$self = entityPlayer;
                }

                @Override
                public int compare(EntityPlayer a, EntityPlayer b) {
                    return Double.compare(a.func_70068_e((Entity)this.val$self), b.func_70068_e((Entity)this.val$self));
                }
            });
            if (near.size() > 3) {
                near = new ArrayList(near.subList(0, 3));
            }
        }
        Iterator<Map.Entry<EntityPlayer, Voice>> it = this.others.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<EntityPlayer, Voice> e = it.next();
            if (near.contains(e.getKey())) continue;
            e.getValue().end();
            it.remove();
            this.otherThrottle.remove(e.getKey());
        }
        for (EntityPlayer p : near) {
            float[] thr = this.otherThrottle.get(p);
            if (thr == null) {
                thr = new float[1];
                this.otherThrottle.put(p, thr);
            }
            thr[0] = p.field_82175_bq ? 1.0f : Math.max(0.0f, thr[0] - 0.08333333f);
            float volume = Math.min(1.0f, vol * (0.75f + 0.25f * thr[0]));
            float pitch = 0.95f + 0.6f * thr[0];
            Voice v = this.others.get(p);
            if (v == null || v.func_147667_k() || this.ticks - v.started > 10 && !mc.func_147118_V().func_147692_c((ISound)v)) {
                if (v != null) {
                    v.end();
                }
                v = new Voice(OTHERS, true, p, volume, pitch, this.ticks);
                ChainsawSound.play(v, pitch, volume);
                this.others.put(p, v);
            }
            v.targetVolume = volume;
            v.targetPitch = pitch;
        }
    }

    private void stopLoops() {
        if (this.idle != null) {
            this.idle.end();
            this.idle = null;
        }
        if (this.full != null) {
            this.full.end();
            this.full = null;
        }
    }

    void stopAll() {
        this.stopLoops();
        if (this.shot != null) {
            this.shot.end();
            this.shot = null;
        }
        for (Voice v : this.others.values()) {
            v.end();
        }
        this.others.clear();
        this.otherThrottle.clear();
        this.wasRunning = false;
        this.demo = null;
    }

    static final class Voice
    extends MovingSound {
        final EntityPlayer at;
        final int started;
        float targetVolume;
        float targetPitch;
        private boolean stop;

        Voice(ResourceLocation location, boolean loop, EntityPlayer at, float volume, float pitch, int tick) {
            super(location);
            this.at = at;
            this.started = tick;
            this.field_147659_g = loop;
            this.field_147665_h = 0;
            this.field_147666_i = at == null ? ISound.AttenuationType.NONE : ISound.AttenuationType.LINEAR;
            this.targetVolume = volume;
            this.targetPitch = pitch;
            this.field_147662_b = Math.max(0.001f, volume);
            this.field_147663_c = pitch;
            this.place();
        }

        private void place() {
            EntityPlayer p;
            Object object = p = this.at != null ? this.at : Minecraft.func_71410_x().field_71439_g;
            if (p != null) {
                this.field_147660_d = (float)p.field_70165_t;
                this.field_147661_e = (float)(p.field_70163_u + (this.at != null ? (double)p.field_70131_O * 0.6 : (double)p.func_70047_e()));
                this.field_147658_f = (float)p.field_70161_v;
            }
        }

        void end() {
            this.stop = true;
            try {
                Minecraft.func_71410_x().func_147118_V().func_147683_b((ISound)this);
            }
            catch (RuntimeException ex) {
                FuriahsVisuals.LOG.debug("Could not stop {}", new Object[]{this.func_147650_b(), ex});
            }
        }

        public void func_73660_a() {
            if (this.stop || this.at != null && (this.at.field_70128_L || this.at.field_70170_p != Minecraft.func_71410_x().field_71441_e)) {
                this.field_147668_j = true;
                return;
            }
            this.field_147662_b = Math.max(5.0E-4f, Math.min(1.0f, this.targetVolume));
            this.field_147663_c = Math.max(0.5f, Math.min(2.0f, this.targetPitch));
            this.place();
        }
    }
}


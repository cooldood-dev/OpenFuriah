/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.network.NetHandlerPlayClient
 *  net.minecraft.client.particle.EffectRenderer
 *  net.minecraft.client.particle.EntityFX
 *  net.minecraft.client.particle.EntityParticleEmitter
 *  net.minecraft.client.renderer.RenderGlobal
 *  net.minecraft.client.renderer.WorldRenderer
 */
package com.furiah.visuals.module.particles;

import com.furiah.visuals.module.particles.ParticleTag;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityParticleEmitter;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;

public final class HookStatus {
    public static final String SPAWN_HEAD = "spawnHead";
    public static final String SPAWN_TAIL = "spawnTail";
    public static final String EMIT_HEAD = "emitHead";
    public static final String EMITTER_SPAWN = "emitterSpawn";
    public static final String DRAW_PARTICLE = "drawParticle";
    public static final String DRAW_START = "drawStart";
    public static final String DRAW_END = "drawEnd";
    public static final String BYPASS_SETTING = "bypassSetting";
    public static final String CRIT_PREDICTION = "critPrediction";
    public static final String SHARP_PREDICTION = "sharpPrediction";
    public static final String CRIT_PACKET = "critPacket";
    private static final Set<String> SEEN = Collections.synchronizedSet(new HashSet());
    private static Set<String> installed;
    private static boolean pluginLoaded;
    private static boolean tagged;
    private static boolean looked;

    private HookStatus() {
    }

    private static void lookUp() {
        if (looked) {
            return;
        }
        looked = true;
        Class[] targets = new Class[]{EffectRenderer.class, EntityParticleEmitter.class, RenderGlobal.class, EntityPlayerSP.class, NetHandlerPlayClient.class, WorldRenderer.class};
        tagged = targets.length > 0 && ParticleTag.class.isAssignableFrom(EntityFX.class);
        try {
            Set set;
            Class<?> plugin = Class.forName("com.furiah.visuals.mixin.FuriahMixinPlugin", false, HookStatus.class.getClassLoader());
            Field loaded = plugin.getField("loaded");
            Field hooks = plugin.getField("INSTALLED");
            pluginLoaded = loaded.getBoolean(null);
            installed = set = (Set)hooks.get(null);
        }
        catch (Throwable e) {
            pluginLoaded = false;
            installed = null;
        }
    }

    public static boolean mixinActive() {
        HookStatus.lookUp();
        return tagged;
    }

    public static boolean has(String hook) {
        HookStatus.lookUp();
        if (!tagged) {
            return false;
        }
        if (SEEN.contains(hook)) {
            return true;
        }
        return installed == null || !pluginLoaded || installed.contains(hook);
    }

    public static void seen(String hook) {
        if (!SEEN.contains(hook)) {
            SEEN.add(hook);
        }
    }

    public static String describe() {
        String[] all;
        HookStatus.lookUp();
        StringBuilder sb = new StringBuilder();
        sb.append(tagged ? "mixins on" : "MIXINS OFF").append(pluginLoaded ? ", plugin" : ", no plugin").append(": ");
        for (String h : all = new String[]{SPAWN_HEAD, SPAWN_TAIL, EMIT_HEAD, EMITTER_SPAWN, DRAW_PARTICLE, DRAW_START, DRAW_END, BYPASS_SETTING, CRIT_PREDICTION, SHARP_PREDICTION, CRIT_PACKET}) {
            sb.append(h).append(HookStatus.has(h) ? "+" : "-").append(' ');
        }
        return sb.toString().trim();
    }
}


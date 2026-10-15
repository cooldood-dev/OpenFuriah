/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Post
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Pre
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package com.furiah.visuals.core;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

final class HudCostProbe {
    private static HudCostProbe instance;
    private final long[] start = new long[RenderGameOverlayEvent.ElementType.values().length];
    private long sum;
    private int frames;

    private HudCostProbe() {
    }

    static void register() {
        if (instance == null) {
            instance = new HudCostProbe();
            MinecraftForge.EVENT_BUS.register((Object)instance);
        }
    }

    private static boolean counted(RenderGameOverlayEvent.ElementType t) {
        switch (t) {
            case HOTBAR: 
            case HEALTH: 
            case ARMOR: 
            case FOOD: 
            case AIR: 
            case EXPERIENCE: 
            case JUMPBAR: 
            case HEALTHMOUNT: {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void pre(RenderGameOverlayEvent.Pre event) {
        if (HudCostProbe.counted(event.type)) {
            this.start[event.type.ordinal()] = System.nanoTime();
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public void post(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL) {
            ++this.frames;
            return;
        }
        if (HudCostProbe.counted(event.type) && this.start[event.type.ordinal()] != 0L) {
            this.sum += System.nanoTime() - this.start[event.type.ordinal()];
            this.start[event.type.ordinal()] = 0L;
        }
    }

    static String take() {
        HudCostProbe p = instance;
        if (p == null || p.frames == 0) {
            return "no frames";
        }
        String s = String.format("%.3f ms a frame (over %d frames)", (double)p.sum / 1000000.0 / (double)p.frames, p.frames);
        p.sum = 0L;
        p.frames = 0;
        return s;
    }
}


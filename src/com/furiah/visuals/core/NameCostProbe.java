/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Post
 *  net.minecraftforge.client.event.RenderLivingEvent$Specials$Post
 *  net.minecraftforge.client.event.RenderLivingEvent$Specials$Pre
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package com.furiah.visuals.core;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

final class NameCostProbe {
    private static NameCostProbe instance;
    private long start;
    private long sum;
    private int frames;
    private int names;

    private NameCostProbe() {
    }

    static void register() {
        if (instance == null) {
            instance = new NameCostProbe();
            MinecraftForge.EVENT_BUS.register((Object)instance);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void pre(RenderLivingEvent.Specials.Pre<?> event) {
        this.start = System.nanoTime();
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public void post(RenderLivingEvent.Specials.Post<?> event) {
        if (this.start != 0L) {
            this.sum += System.nanoTime() - this.start;
            ++this.names;
            this.start = 0L;
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void frame(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL) {
            ++this.frames;
        }
    }

    static String take() {
        NameCostProbe p = instance;
        if (p == null || p.frames == 0) {
            return "no frames";
        }
        String s = String.format("%.3f ms a frame for %.0f names (over %d frames)", (double)p.sum / 1000000.0 / (double)p.frames, (double)p.names / (double)p.frames, p.frames);
        p.sum = 0L;
        p.frames = 0;
        p.names = 0;
        return s;
    }
}


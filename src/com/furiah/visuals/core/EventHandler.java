/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.WorldClient
 *  net.minecraftforge.client.event.ClientChatReceivedEvent
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 *  net.minecraftforge.client.event.EntityViewRenderEvent$RenderFogEvent
 *  net.minecraftforge.client.event.GuiOpenEvent
 *  net.minecraftforge.client.event.GuiScreenEvent$DrawScreenEvent$Post
 *  net.minecraftforge.client.event.GuiScreenEvent$KeyboardInputEvent$Pre
 *  net.minecraftforge.client.event.GuiScreenEvent$MouseInputEvent$Pre
 *  net.minecraftforge.client.event.MouseEvent
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Chat
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Post
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Pre
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.event.RenderPlayerEvent$Pre
 *  net.minecraftforge.client.event.RenderWorldLastEvent
 *  net.minecraftforge.event.entity.player.AttackEntityEvent
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.InputEvent$KeyInputEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$Phase
 *  net.minecraftforge.fml.common.gameevent.TickEvent$RenderTickEvent
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.KitTextures;
import com.furiah.visuals.license.License;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.FogCapture;
import com.furiah.visuals.module.misc.MiscHooks;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.weapons.WeaponHooks;
import com.furiah.visuals.render.post.PostChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

final class EventHandler {
    private final Minecraft mc = Minecraft.func_71410_x();
    private WorldClient lastWorld;

    EventHandler() {
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        FuriahsVisuals mod = FuriahsVisuals.instance;
        GameClock.tick(this.mc);
        ClientClock.tick();
        PostChain.tick();
        License.tick();
        if (this.mc.field_71441_e != this.lastWorld) {
            this.lastWorld = this.mc.field_71441_e;
            TestDummy.onWorldChange();
            mod.getHitConfirmer().clear();
            mod.getModules().worldChanged();
        }
        Keybinds.handle(this.mc);
        mod.tick();
        Combat.tick(this.mc);
        mod.getModules().clientTick();
        if (this.mc.field_71441_e != null && this.mc.field_71439_g != null) {
            TestDummy.tick(this.mc);
            mod.getHitConfirmer().tick(this.mc);
            mod.getModules().tick();
        }
        mod.getConfig().tick();
        if (SelfTest.isActive()) {
            SelfTest.tick();
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (this.mc.field_71439_g != null && event.entityPlayer == this.mc.field_71439_g) {
            FuriahsVisuals.instance.onLocalAttack(event.entityPlayer, event.target);
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.isCanceled() && WeaponHooks.wheelMouse(event.button, event.buttonstate, event.dwheel)) {
            event.setCanceled(true);
            return;
        }
        TestDummy.onMouse(this.mc, event);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            GameClock.frame(this.mc, event.renderTickTime);
            ClientClock.frame(this.mc, event.renderTickTime);
            MiscHooks.frame(this.mc, event.renderTickTime);
            KitTextures.uploadReady();
            WeaponHooks.wheelFrame();
            if (SelfTest.isActive()) {
                SelfTest.frame();
            }
        } else if (SelfTest.isActive()) {
            SelfTest.frameEnd();
        }
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        WeaponHooks.wheelKeyInput();
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (WeaponHooks.wheelScreen(event.gui)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST, receiveCanceled=true)
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type != 2 && event.message != null && this.mc.field_71441_e != null) {
            FuriahsVisuals.instance.getModules().chat(event.message.func_150254_d());
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (event.entityPlayer != null && FuriahsVisuals.instance.getModules().hidesPlayer(event.entityPlayer)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (this.mc.field_71441_e != null) {
            FuriahsVisuals.instance.getModules().fogColors(event);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onFogColorsFinal(EntityViewRenderEvent.FogColors event) {
        if (this.mc.field_71441_e != null) {
            FogCapture.colors(event);
        }
    }

    @SubscribeEvent
    public void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
        if (this.mc.field_71441_e != null) {
            FuriahsVisuals.instance.getModules().renderFog(event);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onRenderFogFinal(EntityViewRenderEvent.RenderFogEvent event) {
        if (this.mc.field_71441_e != null) {
            AmbienceModule ambience = FuriahsVisuals.instance.getAmbience();
            FogCapture.fog(event, ambience == null ? 1.0f : ambience.fogFactor());
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (this.mc.field_71441_e == null) {
            return;
        }
        FxFrame.nextFrame();
        FuriahsVisuals.instance.getModules().renderWorld(event.partialTicks, this.mc.field_71474_y.field_74319_N);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onRenderWorldLastFinal(RenderWorldLastEvent event) {
        if (this.mc.field_71441_e != null) {
            PostChain.beforeHandEvent();
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onRenderHand(RenderHandEvent event) {
        if (this.mc.field_71441_e != null && !event.isCanceled()) {
            FuriahsVisuals.instance.getModules().renderHand(event.partialTicks, event.renderPass);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST, receiveCanceled=true)
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL && this.mc.field_71441_e != null) {
            PostChain.beforeHudEvent(event.partialTicks);
            FuriahsVisuals.instance.getModules().renderOverlay(event.partialTicks);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void onRenderOverlayElement(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL && this.mc.field_71441_e != null && !event.isCanceled() && FuriahsVisuals.instance.getModules().overlayElement(event.type, event.partialTicks)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onChatPosition(RenderGameOverlayEvent.Chat event) {
        if (!event.isCanceled()) {
            UiHooks.chatPosition(event.posX, event.posY);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onRenderOverlayPost(RenderGameOverlayEvent.Post event) {
        if (this.mc.field_71441_e == null) {
            return;
        }
        if (event.type == RenderGameOverlayEvent.ElementType.ALL) {
            FuriahsVisuals.instance.getModules().renderHud(event.partialTicks);
            PostChain.afterHudEvent();
        } else {
            FuriahsVisuals.instance.getModules().overlayElementPost(event.type, event.partialTicks);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        FuriahsVisuals.instance.getModules().screenDrawn(event.gui);
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public void onScreenMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (FuriahsVisuals.instance.getModules().screenMouse(event.gui)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public void onScreenKey(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (FuriahsVisuals.instance.getModules().screenKey(event.gui)) {
            event.setCanceled(true);
        }
    }
}


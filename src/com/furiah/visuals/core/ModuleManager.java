/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.client.event.EntityViewRenderEvent$FogColors
 *  net.minecraftforge.client.event.EntityViewRenderEvent$RenderFogEvent
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.pass.FxPasses;
import com.furiah.visuals.module.Module;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<Module>();
    private final Set<String> reportedErrors = new HashSet<String>();

    public void register(Module module) {
        for (Module m : this.modules) {
            if (!m.getId().equals(module.getId())) continue;
            throw new IllegalArgumentException("Duplicate module id " + module.getId());
        }
        this.modules.add(module);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(this.modules);
    }

    public Module get(String id) {
        for (Module m : this.modules) {
            if (!m.getId().equals(id)) continue;
            return m;
        }
        for (Module m : this.modules) {
            for (String old : m.getLegacyIds()) {
                if (!old.equals(id)) continue;
                return m;
            }
        }
        return null;
    }

    public void tick() {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onTick();
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "tick", e);
            }
        }
    }

    public void renderWorld(float partialTicks, boolean hudHidden) {
        Module m;
        FxPasses.beginFrame();
        for (int i = 0; i < this.modules.size(); ++i) {
            m = this.modules.get(i);
            if (!m.isEnabled() || hudHidden && !m.drawsWithHudHidden()) continue;
            try {
                m.onPrepareWorld(partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "prepare", e);
            }
        }
        try {
            FxPasses.solid();
        }
        catch (LinkageError | RuntimeException e) {
            this.reportPasses("solid pass", e);
        }
        for (int i = 0; i < this.modules.size(); ++i) {
            m = this.modules.get(i);
            if (!m.isEnabled() || hudHidden && !m.drawsWithHudHidden()) continue;
            try {
                m.onRenderWorld(partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "render", e);
            }
        }
        try {
            FxPasses.translucentAndGlow();
        }
        catch (LinkageError | RuntimeException e) {
            this.reportPasses("translucent and glow passes", e);
        }
    }

    private void reportPasses(String what, Throwable e) {
        if (this.reportedErrors.add("passes:" + what + ':' + e.getClass().getName())) {
            FuriahsVisuals.LOG.error("The shared {} failed (further identical errors are not logged)", new Object[]{what, e});
        }
    }

    public void renderHand(float partialTicks, int renderPass) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onRenderHand(partialTicks, renderPass);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "hand", e);
            }
        }
    }

    public void afterHand(float partialTicks) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onAfterHand(partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "after hand", e);
            }
        }
    }

    public void renderOverlay(float partialTicks) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onRenderOverlay(partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "overlay", e);
            }
        }
    }

    public boolean overlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                if (!m.onOverlayElement(type, partialTicks)) continue;
                return true;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "overlay " + type, e);
            }
        }
        return false;
    }

    public void overlayElementPost(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onOverlayElementPost(type, partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "overlay post " + type, e);
            }
        }
    }

    public void fogColors(EntityViewRenderEvent.FogColors event) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onFogColors(event);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "fog", e);
            }
        }
    }

    public void renderFog(EntityViewRenderEvent.RenderFogEvent event) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onRenderFog(event);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "fog distance", e);
            }
        }
    }

    public void attack(EntityPlayer attacker, Entity target) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onAttack(attacker, target);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "attack", e);
            }
        }
    }

    public void chat(String text) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onChat(text);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "chat", e);
            }
        }
    }

    public boolean hidesPlayer(EntityPlayer player) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                if (!m.hidesPlayer(player)) continue;
                return true;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "hide player", e);
            }
        }
        return false;
    }

    public void clientTick() {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onClientTick();
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "client tick", e);
            }
        }
    }

    public void renderHud(float partialTicks) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onRenderHud(partialTicks);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "hud", e);
            }
        }
    }

    public void screenDrawn(GuiScreen screen) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                m.onScreenDrawn(screen);
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "screen", e);
            }
        }
    }

    public boolean screenMouse(GuiScreen screen) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                if (!m.onScreenMouse(screen)) continue;
                return true;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "mouse", e);
            }
        }
        return false;
    }

    public boolean screenKey(GuiScreen screen) {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            if (!m.isEnabled()) continue;
            try {
                if (!m.onScreenKey(screen)) continue;
                return true;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "key", e);
            }
        }
        return false;
    }

    public void worldChanged() {
        for (int i = 0; i < this.modules.size(); ++i) {
            Module m = this.modules.get(i);
            try {
                m.onWorldChange();
                continue;
            }
            catch (LinkageError | RuntimeException e) {
                this.report(m, "world change", e);
            }
        }
    }

    private void report(Module m, String hook, Throwable e) {
        if (this.reportedErrors.add(m.getId() + ':' + hook + ':' + e.getClass().getName())) {
            FuriahsVisuals.LOG.error("Module '{}' failed during {} (further identical errors are not logged)", new Object[]{m.getName(), hook, e});
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.module.MiniSection;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public abstract class UiElement {
    protected final UiModule module;
    protected final MiniSection section;

    protected UiElement(UiModule module, MiniSection section) {
        this.module = module;
        this.section = section;
    }

    public final boolean on() {
        return this.section.on();
    }

    public final MiniSection section() {
        return this.section;
    }

    protected final <S extends Setting> S own(S setting, String group) {
        return this.module.addOwned(this.section, setting.group(group));
    }

    public abstract void addSettings();

    public void applyTheme() {
    }

    public void onRenderOverlay(float partialTicks) {
    }

    public boolean onOverlayElement(RenderGameOverlayEvent.ElementType type, float partialTicks) {
        return false;
    }

    public void onOverlayElementPost(RenderGameOverlayEvent.ElementType type, float partialTicks) {
    }

    public void onAttack(EntityPlayer attacker, Entity target) {
    }

    public void onRenderHud(float partialTicks) {
    }

    public void onTick() {
    }

    public void onClientTick() {
    }

    public void onWorldChange() {
    }

    public boolean wantsGlass() {
        return false;
    }

    public String notice() {
        return null;
    }

    public String loadWarning() {
        return null;
    }

    public void afterLoad() {
    }

    public boolean reshapedOnLoad() {
        return false;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ItemLabel;
import com.furiah.visuals.module.watermark.RollingText;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

final class FpsItem
extends IslandItem {
    final BooleanSetting smooth;
    final ItemLabel label;
    private final RollingText value = new RollingText();
    private float avgFrame = -1.0f;
    private float sinceUpdate;
    private int shown;
    private long sampledFrame = -1L;
    private long sampledNanos;

    FpsItem(WaterMarkModule wm) {
        super(wm, "fps", "FPS", "Frames per second.", IslandIcons.Icon.MONITOR);
        this.icons(IslandIcons.Icon.MONITOR, IslandIcons.Icon.MONITOR, IslandIcons.Icon.CHART, IslandIcons.Icon.BOLT, IslandIcons.Icon.SPEED);
        this.label = new ItemLabel(this, "fps.suffix", "fps", "fps", true, ItemLabel.Place.AFTER);
        this.smooth = this.option(new BooleanSetting("fps.smooth", "Smooth Mode", "Its own average of the frame times, updated four times a second (instead of once a second).", false));
    }

    @Override
    void frame(float dt, IslandDraw d, IslandStyle s) {
        int fps;
        long frame = GameClock.frame();
        if (frame != this.sampledFrame) {
            float real;
            long now = System.nanoTime();
            if (frame == this.sampledFrame + 1L && (real = Math.min(0.1f, Math.max(0.0f, (float)(now - this.sampledNanos) / 1.0E9f))) > 0.0f && real < 1.0f) {
                this.avgFrame = this.avgFrame < 0.0f ? real : this.avgFrame + (real - this.avgFrame) * (1.0f - (float)Math.exp(-real / 0.5f));
            }
            this.sampledFrame = frame;
            this.sampledNanos = now;
        }
        this.sinceUpdate += dt;
        if (this.smooth.get()) {
            if (this.sinceUpdate < 0.25f && this.value.get().length() > 0) {
                fps = this.shown;
            } else {
                this.sinceUpdate = 0.0f;
                fps = this.avgFrame > 0.0f ? Math.round(1.0f / this.avgFrame) : Minecraft.func_175610_ah();
            }
        } else {
            fps = Minecraft.func_175610_ah();
        }
        if (fps != this.shown || this.value.get().isEmpty()) {
            this.shown = fps;
            this.value.set(Integer.toString(fps), fps, this.wm.rolling());
        }
        this.value.update(dt);
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        return this.iconSpace(s) + this.label.width(d, s) + this.value.width(d, false, s.font);
    }

    @Override
    String panelValue() {
        return Minecraft.func_175610_ah() + " fps";
    }

    @Override
    String panelDescription() {
        return "Frames per second";
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        x = this.drawIcon(d, s, x, cy);
        if (this.label.before()) {
            x = this.label.draw(d, s, x, cy);
        }
        this.value.draw(d, false, s.font, x, cy, s.text);
        if (this.label.after()) {
            this.label.draw(d, s, x + this.value.width(d, false, s.font), cy);
        }
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        hit.set(this, x - s.pad, cy - s.height / 2.0f, this.measure(this.wm.draw(), s) + s.pad * 2.0f, s.height, 0, this.smooth.get() ? "Frames per second (smoothed)" : "Frames per second", false);
        return true;
    }
}


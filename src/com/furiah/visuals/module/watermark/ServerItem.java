/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ServerData
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ItemLabel;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

final class ServerItem
extends IslandItem {
    final BooleanSetting streamer;
    final ItemLabel label;
    private String text = "";
    private float textW;
    private int measuredPx;
    private String measured;

    ServerItem(WaterMarkModule wm) {
        super(wm, "server", "Server IP", "The server you play on.", IslandIcons.Icon.GLOBE);
        this.icons(IslandIcons.Icon.GLOBE, IslandIcons.Icon.GLOBE, IslandIcons.Icon.SERVER, IslandIcons.Icon.WIFI, IslandIcons.Icon.PIN);
        this.label = new ItemLabel(this, "server.label", "server", "IP", false, ItemLabel.Place.BEFORE);
        this.streamer = this.option(new BooleanSetting("server.streamer", "Streamer Mode", "Shows the server's name from your server list (or \"Hidden\") instead of its address.", false));
    }

    @Override
    void tick() {
        this.text = ServerItem.label(Minecraft.func_71410_x(), this.streamer.get());
    }

    static String label(Minecraft mc, boolean streamer) {
        if (mc.field_71441_e == null) {
            return "Menu";
        }
        if (mc.func_71356_B()) {
            return "Singleplayer";
        }
        ServerData data = mc.func_147104_D();
        if (data == null) {
            return "Multiplayer";
        }
        if (data.func_181041_d()) {
            return "LAN";
        }
        if (streamer) {
            String name = data.field_78847_a;
            return name == null || name.trim().isEmpty() || name.equalsIgnoreCase(data.field_78845_b) || name.equals("Minecraft Server") ? "Hidden" : name.trim();
        }
        return data.field_78845_b == null ? "Multiplayer" : data.field_78845_b;
    }

    @Override
    String panelValue() {
        return this.text;
    }

    @Override
    String panelDescription() {
        return "The server's address";
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        int px = d.pixels(s.font);
        if (px != this.measuredPx || !this.text.equals(this.measured)) {
            this.measuredPx = px;
            this.measured = this.text;
            this.textW = d.width(false, s.font, this.text);
        }
        return this.iconSpace(s) + this.label.width(d, s) + this.textW;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        x = this.drawIcon(d, s, x, cy);
        if (this.label.before()) {
            x = this.label.draw(d, s, x, cy);
        }
        d.textMiddle(false, s.font, this.text, x, cy, s.text);
        if (this.label.after()) {
            this.label.draw(d, s, x + this.textW, cy);
        }
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        hit.set(this, x - s.pad, cy - s.height / 2.0f, this.measure(this.wm.draw(), s) + s.pad * 2.0f, s.height, 0, this.streamer.get() ? "Streamer mode: the address is hidden" : "Server address", false);
        return true;
    }
}


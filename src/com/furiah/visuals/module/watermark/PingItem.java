/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.network.NetworkPlayerInfo
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.ItemLabel;
import com.furiah.visuals.module.watermark.RollingText;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;

final class PingItem
extends IslandItem {
    private static final int GOOD = -10755203;
    private static final int OK = -3611813;
    private static final int SLOW = -19129;
    private static final int BAD = -42406;
    final BooleanSetting qualityColors;
    final ItemLabel label;
    private final RollingText value = new RollingText();
    private int ping = -1;

    PingItem(WaterMarkModule wm) {
        super(wm, "ping", "Ping", "Your ping, from the server's tab list (nothing is sent to measure it).", IslandIcons.Icon.SIGNAL);
        this.icons(IslandIcons.Icon.SIGNAL, IslandIcons.Icon.SIGNAL, IslandIcons.Icon.WIFI, IslandIcons.Icon.CHART, IslandIcons.Icon.BOLT).tip(IslandIcons.Icon.SIGNAL, "Signal bars: as many lit as your connection is good");
        BooleanSupplier hasIcon = new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return PingItem.this.iconChoice.get() != null;
            }
        };
        this.qualityColors = (BooleanSetting)this.option(new BooleanSetting("ping.qualityColors", "Quality Colors", "The icon turns green, yellow, orange or red with your ping.", true).visibleWhen(hasIcon));
        this.iconTint.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return !PingItem.this.qualityColors.get();
            }
        });
        this.label = new ItemLabel(this, "ping.label", "ping", "ms", true, ItemLabel.Place.AFTER);
    }

    @Override
    boolean available() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71441_e != null && !mc.func_71356_B();
    }

    @Override
    void tick() {
        NetworkPlayerInfo info;
        Minecraft mc = Minecraft.func_71410_x();
        int p = -1;
        if (mc.field_71439_g != null && mc.func_147114_u() != null && (info = mc.func_147114_u().func_175102_a(mc.field_71439_g.func_110124_au())) != null) {
            p = info.func_178853_c();
        }
        if (p != this.ping || this.value.get().isEmpty()) {
            this.ping = p;
            this.value.set(p <= 0 ? "\u2014" : Integer.toString(p), p, this.wm.rolling());
        }
    }

    @Override
    void frame(float dt, IslandDraw d, IslandStyle s) {
        this.value.update(dt);
    }

    @Override
    String panelValue() {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null) {
            return "Shows on a server";
        }
        if (mc.func_71356_B()) {
            return "Hidden in singleplayer";
        }
        return this.ping <= 0 ? "Not reported yet" : this.ping + " ms";
    }

    @Override
    String panelDescription() {
        return "Your ping";
    }

    private float iconWidth(IslandStyle s) {
        return this.iconChoice.get() == IslandIcons.Icon.SIGNAL ? s.icon * 0.95f : s.icon;
    }

    @Override
    float iconSpace(IslandStyle s) {
        return this.showsIcon() ? this.iconWidth(s) + s.gap : 0.0f;
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        return this.iconSpace(s) + this.label.width(d, s) + this.value.width(d, false, s.font);
    }

    private int quality() {
        if (this.ping <= 0) {
            return 0;
        }
        return this.ping < 80 ? 4 : (this.ping < 150 ? 3 : (this.ping < 250 ? 2 : 1));
    }

    private int color() {
        switch (this.quality()) {
            case 4: {
                return -10755203;
            }
            case 3: {
                return -3611813;
            }
            case 2: {
                return -19129;
            }
            case 1: {
                return -42406;
            }
        }
        return 0;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        if (this.showsIcon()) {
            int lit;
            int q = this.quality();
            float w = this.iconWidth(s);
            int n = q == 0 ? s.muted : (lit = this.qualityColors.get() ? this.color() : this.iconColor(s, x + w / 2.0f));
            if (this.iconChoice.get() == IslandIcons.Icon.SIGNAL) {
                float bw = w / 4.0f * 0.62f;
                float step = w / 4.0f;
                float h = s.icon;
                for (int i = 0; i < 4; ++i) {
                    float bh = h * (0.34f + 0.22f * (float)i);
                    d.rect(x + (float)i * step, cy + h / 2.0f - bh, bw, bh, i < q ? lit : s.muted & 0xFFFFFF | 0x66000000);
                }
            } else {
                d.icon(this.iconChoice.get(), x, cy - s.icon / 2.0f, s.icon, lit);
            }
            x += w + s.gap;
        }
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
        String tip = this.ping <= 0 ? "Ping: not reported yet" : (this.ping < 80 ? "Ping: good" : (this.ping < 150 ? "Ping: fine" : (this.ping < 250 ? "Ping: slow" : "Ping: bad")));
        hit.set(this, x - s.pad, cy - s.height / 2.0f, this.measure(this.wm.draw(), s) + s.pad * 2.0f, s.height, 0, tip, false);
        return true;
    }
}


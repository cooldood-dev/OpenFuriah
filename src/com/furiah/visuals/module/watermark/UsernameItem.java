/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.misc.skins.SkinHooks;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;

final class UsernameItem
extends IslandItem {
    final BooleanSetting head = this.option(new BooleanSetting("user.head", "Show Head", "Your player head before the name.", true));
    private String name = "";
    private float nameW;
    private int measuredPx;
    private String measuredName;
    private int skin;

    UsernameItem(WaterMarkModule wm) {
        super(wm, "user", "Username", "Your player head and name.", IslandIcons.Icon.APP);
    }

    @Override
    void tick() {
        Minecraft mc = Minecraft.func_71410_x();
        this.name = mc.field_71439_g != null ? mc.field_71439_g.func_70005_c_() : mc.func_110432_I().func_111285_a();
        this.skin = this.head.get() ? UsernameItem.skinTexture() : 0;
    }

    @Override
    String panelValue() {
        return this.name;
    }

    @Override
    String panelDescription() {
        return "Your name and head";
    }

    private float headSize(IslandStyle s) {
        return Math.round(s.icon * 1.25f);
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        int px = d.pixels(s.font);
        if (px != this.measuredPx || !this.name.equals(this.measuredName)) {
            this.measuredPx = px;
            this.measuredName = this.name;
            this.nameW = d.width(false, s.font, this.name);
        }
        return (this.head.get() ? this.headSize(s) + s.gap : 0.0f) + this.nameW;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        if (this.head.get()) {
            float size = this.headSize(s);
            int texture = this.skin;
            if (texture > 0) {
                float y = cy - size / 2.0f;
                float r = size * 0.24f;
                d.roundedImage(texture, x, y, size, size, r, 0.125f, 0.125f, 0.25f, 0.25f, -1);
                d.roundedImage(texture, x, y, size, size, r, 0.625f, 0.125f, 0.75f, 0.25f, -1);
            }
            x += size + s.gap;
        }
        d.textMiddle(false, s.font, this.name, x, cy, s.text);
    }

    private static int skinTexture() {
        Minecraft mc = Minecraft.func_71410_x();
        ResourceLocation loc = SkinHooks.ownSkin();
        ITextureObject tex = mc.func_110434_K().func_110581_b(loc);
        if (tex == null) {
            mc.func_110434_K().func_110577_a(loc);
            tex = mc.func_110434_K().func_110581_b(loc);
        }
        return tex == null ? 0 : tex.func_110552_b();
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        hit.set(this, x - s.pad, cy - s.height / 2.0f, this.measure(this.wm.draw(), s) + s.pad * 2.0f, s.height, 0, "Signed in as " + this.name, false);
        return true;
    }
}


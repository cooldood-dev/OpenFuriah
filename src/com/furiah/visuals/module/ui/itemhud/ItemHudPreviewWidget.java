/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.module.ui.itemhud;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.itemhud.ItemHudElement;
import com.furiah.visuals.module.ui.itemhud.ItemHudRenderer;
import com.furiah.visuals.module.ui.itemhud.ItemHudState;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

final class ItemHudPreviewWidget
extends RowWidget {
    private static final float BOX_H = 120.0f;
    private static final String[] TESTS = new String[]{"Damage", "Heal", "Absorption", "Poison", "Regen", "Pickup", "Switch", "Level Up", "Under Water", "Ride"};
    private final ItemHudElement element;
    private final ItemHudRenderer renderer = new ItemHudRenderer();
    private final ItemHudState state = new ItemHudState();
    private final HudLook look = new HudLook();
    private final Pill[] pills = new Pill[TESTS.length];
    private final long start = ClientClock.nanos();
    private long lastFrame;
    private long hurtUntil;
    private int airTick;
    private float testsH = 20.0f;

    ItemHudPreviewWidget(ItemHudElement element) {
        this.element = element;
        for (int i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        element.lastPreview = this;
        ItemStack[] items = new ItemStack[]{new ItemStack(Items.field_151048_u), new ItemStack((Item)Items.field_151031_f), new ItemStack(Items.field_151035_b), new ItemStack(Blocks.field_150344_f, 48), new ItemStack(Items.field_151153_ao, 3), new ItemStack(Items.field_151079_bi, 16), new ItemStack(Items.field_151083_be, 12), null, new ItemStack(Items.field_151131_as)};
        items[2].func_77964_b(180);
        System.arraycopy(items, 0, this.state.slots, 0, 9);
        this.state.survival = true;
        this.state.health = 15.0f;
        this.state.maxHealth = 20.0f;
        this.state.food = 14;
        this.state.saturation = 3.0f;
        this.state.armor = 12;
        this.state.air = 300;
        this.state.level = 23;
        this.state.xp = 0.55f;
        this.state.xpShown = true;
        this.state.mountMax = 22.0f;
        this.state.mountHealth = 15.0f;
    }

    @Override
    public float height() {
        return 126.0f + this.testsH + 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        float bx = this.x;
        float by = this.y;
        float bw = this.w;
        float bh = 120.0f;
        Ui.gradientV(bx, by, bw, bh, 8.0f, -8411430, -10843586);
        float menuPx = Ui.px;
        Minecraft mc = Minecraft.func_71410_x();
        float sf = (float)new ScaledResolution(mc).func_78325_e() * this.element.scale.getFloat();
        float wantW = 200.0f;
        float wantH = 80.0f;
        float fit = Math.min(1.0f, Math.min((bw - 10.0f) * menuPx / (wantW * sf), (bh - 8.0f) * menuPx / (wantH * sf)));
        float unitPx = sf * fit;
        float u = unitPx / menuPx;
        long now = ClientClock.nanos();
        float realDt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        this.state.ticks = (int)((now - this.start) / 50000000L);
        this.state.partial = (float)((now - this.start) % 50000000L) / 5.0E7f;
        this.state.hurtTime = now < this.hurtUntil;
        float screenW = bw / u;
        float screenH = (bh - 4.0f) / u;
        Ui.pushScissor(bx, by, bw, bh);
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)bx, (float)(by + 2.0f), (float)0.0f);
        GlStateManager.func_179152_a((float)u, (float)u, (float)1.0f);
        float savedOffset = Ui.offsetY;
        Ui.px = unitPx;
        Ui.offsetY = savedOffset * menuPx / unitPx + (by + 2.0f) * menuPx / unitPx;
        try {
            HudLook l = this.element.updateLook(this.look, unitPx, realDt);
            l.glass = false;
            ItemHudRenderer.Style st = this.element.style(l);
            float speed = this.element.speed();
            this.renderer.rightEdge = (float)((int)screenW / 2) + 91.0f;
            this.renderer.layout(this.state, st, screenW, realDt, speed);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            this.renderer.hotbar(this.state, st, l, screenW, screenH, realDt, speed, l.colors.accent);
            this.renderer.hearts(this.state, st, l.colors.accent, screenH, realDt, speed);
            this.renderer.armor(this.state, st, screenH, 1.0f);
            if (this.state.mounted) {
                this.renderer.mount(this.state, st, screenH, 1.0f);
            } else {
                this.renderer.food(this.state, st, screenH, 1.0f);
            }
            this.renderer.air(this.state, st, screenH, 1.0f);
            this.renderer.xp(this.state, st, l, l.colors.accent, screenW, screenH, realDt, speed);
        }
        finally {
            Ui.px = menuPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179121_F();
            Ui.popScissor();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179118_c();
            GlStateManager.func_179098_w();
            GlStateManager.func_179140_f();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        if (fit < 0.99f) {
            String label = Math.round(fit * 100.0f) + "% of its size";
            float lw = Ui.width(label, 7.6f) + 12.0f;
            Ui.roundRect(bx + 5.0f, by + 5.0f, lw, 13.0f, 6.5f, -1946157056);
            Ui.textMiddle(label, bx + 11.0f, by + 11.5f, 7.6f, -251658241, false);
        }
        float tx = this.x;
        float ty = this.y + 120.0f + 6.0f;
        for (int i = 0; i < TESTS.length; ++i) {
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, TESTS[i]);
            boolean on = i == 3 && (this.state.poison || this.state.wither) || i == 4 && this.state.regen || i == 8 && this.state.underwater || i == 9 && this.state.mounted;
            this.pills[i].draw(TESTS[i], mx, my, dt, accent, on, true);
            tx += tw + 5.0f;
        }
        this.testsH = ty - (this.y + 120.0f + 6.0f) + 20.0f;
        int steps = Math.max(0, Math.min(300, this.state.ticks - this.airTick));
        this.airTick = this.state.ticks;
        this.state.air = this.state.underwater ? Math.max(0, this.state.air - 3 * steps) : Math.min(300, this.state.air + 12 * steps);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            this.test(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void test(int i) {
        long now = ClientClock.nanos();
        switch (i) {
            case 0: {
                this.state.health = Math.max(1.0f, this.state.health - 5.0f);
                this.hurtUntil = now + 500000000L;
                break;
            }
            case 1: {
                this.state.health = Math.min(this.state.maxHealth, this.state.health + 4.0f);
                this.hurtUntil = now + 500000000L;
                break;
            }
            case 2: {
                this.state.absorption = this.state.absorption > 0.0f ? 0.0f : 4.0f;
                break;
            }
            case 3: {
                if (!this.state.poison && !this.state.wither) {
                    this.state.poison = true;
                    break;
                }
                if (this.state.poison) {
                    this.state.poison = false;
                    this.state.wither = true;
                    break;
                }
                this.state.wither = false;
                break;
            }
            case 4: {
                this.state.regen = !this.state.regen;
                break;
            }
            case 5: {
                ItemStack planks = this.state.slots[3];
                if (planks == null) break;
                planks.field_77994_a = Math.min(64, planks.field_77994_a + 8);
                planks.field_77992_b = 5;
                break;
            }
            case 6: {
                this.state.selected = (this.state.selected + 1) % 9;
                break;
            }
            case 7: {
                ++this.state.level;
                this.state.xp = 0.1f;
                break;
            }
            case 8: {
                this.state.underwater = !this.state.underwater;
                break;
            }
            case 9: {
                this.state.mounted = !this.state.mounted;
                break;
            }
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "Takes two and a half hearts: lost hearts shrink away, the bar leaves a trail";
                }
                case 1: {
                    return "Heals two hearts: they pop in";
                }
                case 2: {
                    return "Two gold absorption hearts (on and off)";
                }
                case 3: {
                    return "Poison, then wither, then neither";
                }
                case 4: {
                    return "Regeneration: the wave along the hearts";
                }
                case 5: {
                    return "Picks up eight planks: their slot pops";
                }
                case 6: {
                    return "The next slot: the highlight glides (from the last slot round to the first)";
                }
                case 7: {
                    return "One level more: the bar fills and sparkles";
                }
                case 8: {
                    return "Under water: air bubbles above the hunger";
                }
            }
            return "Riding: the mount's hearts take the hunger's place";
        }
        return null;
    }
}


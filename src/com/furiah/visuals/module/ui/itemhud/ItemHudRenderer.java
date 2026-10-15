/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.ui.itemhud;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.module.ui.itemhud.HudIcons;
import com.furiah.visuals.module.ui.itemhud.ItemHudState;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

final class ItemHudRenderer {
    static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    static final int HEART_RED = -50354;
    static final int FOOD_ORANGE = -875952;
    static final int ARMOR_SILVER = -2235414;
    static final int ARMOR_STEEL = -7363649;
    static final int AIR_BLUE = -6301441;
    static final int BONE_TOP = -265242;
    static final int BONE = -1517116;
    static final int POISON = -8535477;
    static final int WITHER = -11908526;
    static final int ABSORPTION = -10934;
    static final int HUNGER_EFFECT = -7617718;
    static final int MOUNT = -30116;
    private final Spring base = new Spring();
    private final Spring heartsX = new Spring();
    private final Spring heartsH = new Spring();
    private final Spring armorX = new Spring();
    private final Spring armorH = new Spring();
    private final Spring foodH = new Spring();
    private final Spring airH = new Spring();
    private float heartsA = 1.0f;
    private float armorA = 1.0f;
    private float foodA = 1.0f;
    private float airA = 1.0f;
    private float xpA = 1.0f;
    int leftAfterHearts;
    int leftAfterArmor;
    int rightAfterFood;
    int rightAfterAir;
    boolean centeredArmor;
    private final Spring selection = new Spring();
    private int lastSelected = -1;
    private final float[] pop = new float[]{1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    private final int[] lastCount = new int[9];
    private final int[] lastAnim = new int[9];
    float selectedAt;
    private final float[] heartPop = new float[64];
    private final float[] heartGhost = new float[64];
    private final int[] heartFill = new int[64];
    private final int[] ghostFill = new int[64];
    private final Random rand = new Random();
    private int playerHealth;
    private int lastPlayerHealth;
    private long lastSystemTime;
    private long healthUpdateCounter;
    private float ghostHealth = -1.0f;
    private float ghostHold;
    private float xpShown = -1.0f;
    private int lastLevel = -1;
    private final float[] sparkX = new float[16];
    private final float[] sparkT = new float[16];
    float topOfHud;
    private final float[] liftOf = new float[9];
    float itemTop;
    float rightEdge;

    ItemHudRenderer() {
    }

    static int heartsHeight(ItemHudState s) {
        int rows = MathHelper.func_76123_f((float)((s.maxHealth + s.absorption) / 2.0f / 10.0f));
        int rowH = Math.max(10 - (rows - 2), 3);
        int h = rows * rowH;
        if (rowH != 10) {
            h += 10 - rowH;
        }
        return h;
    }

    private static int mountRows(ItemHudState s) {
        int hearts = Math.min(30, (int)(s.mountMax + 0.5f) / 2);
        return Math.max(1, (hearts + 9) / 10);
    }

    void layout(ItemHudState s, Style st, float w, float dt, float speed) {
        int after;
        float rH;
        float fH;
        float aH;
        float ax;
        float hx;
        float hearts;
        float b;
        boolean instant = speed <= 0.0f;
        float omega = 24.0f * Math.max(0.3f, speed);
        boolean heartsOn = s.survival && !st.hideHearts;
        boolean armorOn = s.survival && !st.hideArmor;
        boolean foodOn = s.survival && (s.mounted || !st.hideFood);
        boolean airOn = s.survival && s.underwater && !st.hideAir;
        boolean bars = st.icons == 2;
        float f = b = st.hideXp && !s.horse ? 32.0f : 39.0f;
        float f2 = heartsOn ? (bars ? 10.0f : (float)ItemHudRenderer.heartsHeight(s)) : (hearts = 0.0f);
        float food = foodOn ? (s.mounted ? (bars ? 10.0f : (float)ItemHudRenderer.mountRows(s) * 10.0f) : 10.0f) : 0.0f;
        float armorRow = armorOn ? 10.0f : 0.0f;
        float mid = (int)w / 2;
        if (!st.centered) {
            ax = hx = mid - 91.0f;
            aH = b + hearts;
            fH = b;
            rH = b + food;
            this.centeredArmor = false;
        } else {
            hx = mid - 40.0f;
            float top = b + hearts;
            if (!foodOn) {
                ax = hx;
                this.centeredArmor = true;
                aH = top;
                fH = top + armorRow;
                rH = top + armorRow;
            } else {
                ax = mid - 91.0f;
                this.centeredArmor = false;
                aH = top;
                fH = top;
                rH = top + food;
            }
        }
        ItemHudRenderer.step(this.base, b, omega, dt, instant);
        ItemHudRenderer.step(this.heartsX, hx, omega, dt, instant);
        ItemHudRenderer.step(this.heartsH, hearts, omega, dt, instant);
        ItemHudRenderer.step(this.armorX, ax, omega, dt, instant);
        ItemHudRenderer.step(this.armorH, aH, omega, dt, instant);
        ItemHudRenderer.step(this.foodH, fH, omega, dt, instant);
        ItemHudRenderer.step(this.airH, rH, omega, dt, instant);
        float fade = instant ? 1000.0f : 12.0f * speed;
        this.heartsA = Easing.approach(this.heartsA, heartsOn ? 1.0f : 0.0f, fade, dt);
        this.armorA = Easing.approach(this.armorA, armorOn ? 1.0f : 0.0f, fade, dt);
        this.foodA = Easing.approach(this.foodA, foodOn ? 1.0f : 0.0f, fade, dt);
        this.airA = Easing.approach(this.airA, airOn ? 1.0f : 0.0f, fade, dt);
        this.xpA = Easing.approach(this.xpA, st.hideXp ? 0.0f : 1.0f, fade, dt);
        this.leftAfterHearts = after = Math.round(this.base.value + this.heartsH.value);
        this.leftAfterArmor = Math.round(this.armorH.value) + (armorOn ? 10 : 0);
        this.rightAfterFood = Math.round(this.foodH.value) + Math.round(food);
        this.rightAfterAir = Math.round(this.airH.value) + (airOn ? 10 : 0);
        this.topOfHud = Math.max(this.leftAfterArmor, this.rightAfterAir);
    }

    private static void step(Spring sp, float target, float omega, float dt, boolean instant) {
        if (instant || !sp.isStarted()) {
            sp.snap(target);
        } else {
            sp.update(target, omega, dt);
        }
    }

    int leftAtHearts() {
        return Math.round(this.base.value);
    }

    float baseValue() {
        return this.base.value;
    }

    int armorTop() {
        return Math.round(this.armorH.value);
    }

    int foodTop() {
        return Math.round(this.foodH.value);
    }

    int airTop() {
        return Math.round(this.airH.value);
    }

    void hotbar(ItemHudState s, Style st, HudLook look, float w, float h, float dt, float speed, int accent) {
        float sel;
        float x = (float)((int)w / 2) - 91.0f;
        float y = h - 22.0f;
        this.itemTop = h - 19.0f;
        if (this.lastSelected < 0 || st.instant || speed <= 0.0f) {
            this.selection.snap(s.selected);
        } else {
            float target = (float)s.selected + 9.0f * (float)Math.round((this.selection.value - (float)s.selected) / 9.0f);
            this.selection.update(target, 55.0f * Math.max(0.5f, speed), dt);
            if (this.selection.isSettled(target)) {
                this.selection.snap(s.selected);
            }
        }
        this.lastSelected = s.selected;
        this.selectedAt = sel = (this.selection.value % 9.0f + 9.0f) % 9.0f;
        float r = Math.min(look.radius, 6.0f);
        if (st.themed) {
            HudPanel.background(x, y, 182.0f, 22.0f, r, look, st.bgOpacity);
            int text = look.colors.text | 0xFF000000;
            if (st.dividers) {
                ItemHudRenderer.dividers(x, y, ColorUtil.mulAlpha(text, 0.1f));
            }
            this.selectionBox(x, y, sel, accent, st);
            if (sel > 8.0f) {
                this.selectionBox(x, y, sel - 9.0f, accent, st);
            }
            HudPanel.foreground(x, y, 182.0f, 22.0f, r, look, st.bgOpacity);
        } else {
            Minecraft.func_71410_x().func_110434_K().func_110577_a(WIDGETS);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            ItemHudRenderer.texture(x, y, 0, 0, 182, 22, -90.0f);
            if (sel > 8.0f) {
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)(9.0f - sel));
                ItemHudRenderer.texture(x - 1.0f + 160.0f, y - 1.0f, 0, 22, 24, 22, -90.0f);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)(sel - 8.0f));
                ItemHudRenderer.texture(x - 1.0f, y - 1.0f, 0, 22, 24, 22, -90.0f);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            } else {
                ItemHudRenderer.texture(x - 1.0f + sel * 20.0f, y - 1.0f, 0, 22, 24, 22, -90.0f);
            }
        }
        this.items(s, st, x, dt, speed);
    }

    private static void dividers(float x, float y, int c) {
        float lineW = 1.0f / Ui.px;
        GlStateManager.func_179090_x();
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        int r = c >> 16 & 0xFF;
        int g = c >> 8 & 0xFF;
        int b = c & 0xFF;
        int a = c >>> 24;
        for (int i = 1; i < 9; ++i) {
            float lx = (float)Math.round((x + 1.0f + 20.0f * (float)i) * Ui.px) / Ui.px - lineW / 2.0f;
            wr.func_181662_b((double)lx, (double)(y + 17.0f), 0.0).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)(lx + lineW), (double)(y + 17.0f), 0.0).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)(lx + lineW), (double)(y + 5.0f), 0.0).func_181669_b(r, g, b, a).func_181675_d();
            wr.func_181662_b((double)lx, (double)(y + 5.0f), 0.0).func_181669_b(r, g, b, a).func_181675_d();
        }
        tess.func_78381_a();
        GlStateManager.func_179098_w();
    }

    private void selectionBox(float x, float y, float sel, int accent, Style st) {
        float bx = x + 1.0f + 20.0f * sel;
        float by = y + 1.0f;
        if (bx < x - 10.0f || bx > x + 182.0f) {
            return;
        }
        float vis = Easing.clamp01(1.0f - Math.max(x - bx, bx + 20.0f - (x + 182.0f)) / 20.0f);
        int a = accent | 0xFF000000;
        if (st.selectionGlow) {
            Ui.glow(bx + 10.0f, by + 10.0f, 30.0f, ColorUtil.mulAlpha(a, 0.35f * vis));
        }
        Ui.roundRect(bx, by, 20.0f, 20.0f, 4.0f, ColorUtil.mulAlpha(a, 0.22f * vis));
        Ui.outline(bx, by, 20.0f, 20.0f, 4.0f, Math.max(1.0f, (float)Math.round(Ui.px * 0.5f)) / Ui.px, ColorUtil.mulAlpha(a, 0.85f * vis));
    }

    private void items(ItemHudState s, Style st, float x, float dt, float speed) {
        Minecraft mc = Minecraft.func_71410_x();
        RenderItem ri = mc.func_175599_af();
        GlStateManager.func_179091_B();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        RenderHelper.func_74520_c();
        float sel = this.selectedAt;
        for (int i = 0; i < 9; ++i) {
            boolean moved;
            int anim;
            ItemStack stack = s.slots[i];
            int count = stack == null ? 0 : stack.field_77994_a;
            int n = anim = stack == null ? 0 : stack.field_77992_b;
            if (stack != null && (anim > this.lastAnim[i] || count > this.lastCount[i] && this.lastCount[i] > 0)) {
                this.pop[i] = 0.0f;
            }
            this.lastCount[i] = count;
            this.lastAnim[i] = anim;
            float f = this.pop[i] = speed <= 0.0f ? 1.0f : Math.min(1.0f, this.pop[i] + dt * speed / 0.28f);
            if (stack == null) continue;
            float itemX = x + 3.0f + 20.0f * (float)i;
            float d = Math.abs(sel - (float)i);
            d = Math.min(d, 9.0f - d);
            float near = st.lift ? Math.max(0.0f, 1.0f - d) : 0.0f;
            float popNow = this.pop[i] >= 1.0f ? 0.0f : (float)Math.sin(Math.PI * (double)this.pop[i]) * 0.18f;
            float scale = 1.0f + 0.1f * near + popNow;
            float lift = near;
            int baseY = Math.round(this.itemTop);
            boolean bl = moved = scale != 1.0f || lift != 0.0f;
            if (moved) {
                GlStateManager.func_179094_E();
                GlStateManager.func_179109_b((float)(itemX + 8.0f), (float)((float)baseY + 8.0f - lift), (float)0.0f);
                GlStateManager.func_179152_a((float)scale, (float)scale, (float)1.0f);
                GlStateManager.func_179109_b((float)(-(itemX + 8.0f)), (float)(-((float)baseY + 8.0f)), (float)0.0f);
            }
            ri.func_180450_b(stack, Math.round(itemX), baseY);
            if (moved) {
                GlStateManager.func_179121_F();
            }
            this.liftOf[i] = lift;
        }
        RenderHelper.func_74518_a();
        GlStateManager.func_179101_C();
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        boolean batch = st.modFontCounts;
        if (batch) {
            HudFont.beginBatch();
        }
        for (int i = 0; i < 9; ++i) {
            ItemStack stack = s.slots[i];
            if (stack == null) continue;
            this.overlay(st, ri, mc.field_71466_p, stack, Math.round(x + 3.0f + 20.0f * (float)i), (float)Math.round(this.itemTop) - this.liftOf[i]);
        }
        if (batch) {
            HudFont.endBatch();
        }
        GlStateManager.func_179126_j();
        GlStateManager.func_179084_k();
    }

    private void overlay(Style st, RenderItem ri, FontRenderer fr, ItemStack stack, float x, float y) {
        if (!st.modFontCounts && !st.roundedDurability) {
            ri.func_175030_a(fr, stack, (int)x, (int)y);
            return;
        }
        GlStateManager.func_179140_f();
        GlStateManager.func_179097_i();
        GlStateManager.func_179147_l();
        if (st.roundedDurability && stack.func_77973_b().showDurabilityBar(stack)) {
            double used = stack.func_77973_b().getDurabilityForDisplay(stack);
            float left = (float)Math.max(0.0, Math.min(1.0, 1.0 - used));
            Ui.roundRect(x + 2.0f, y + 13.0f, 13.0f, 2.0f, 1.0f, -871362544);
            int c = ColorUtil.hsv(left * 0.33f, 0.85f, 1.0f) | 0xFF000000;
            Ui.roundRect(x + 2.0f, y + 13.0f, Math.max(1.2f, 13.0f * left), 2.0f, 1.0f, c);
        } else if (!st.roundedDurability && stack.func_77973_b().showDurabilityBar(stack)) {
            ri.func_180453_a(fr, stack, (int)x, (int)y, "");
            GlStateManager.func_179140_f();
            GlStateManager.func_179097_i();
        }
        if (stack.field_77994_a != 1) {
            String n;
            String string = n = stack.field_77994_a < 1 ? "\u00a7c" + stack.field_77994_a : String.valueOf(stack.field_77994_a);
            if (st.modFontCounts) {
                float tw = HudFont.width(n);
                HudFont.draw(n, x + 17.0f - tw, y + 9.0f, -1, true);
            } else {
                fr.func_175063_a(n, x + 19.0f - 2.0f - (float)fr.func_78256_a(n), y + 6.0f + 3.0f, 0xFFFFFF);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.func_179147_l();
            }
        }
    }

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private boolean flash(ItemHudState s, int health) {
        boolean highlight = this.healthUpdateCounter > (long)s.ticks && (this.healthUpdateCounter - (long)s.ticks) / 3L % 2L == 1L;
        long now = ClientClock.millis();
        if (health < this.playerHealth && s.hurtTime) {
            this.lastSystemTime = now;
            this.healthUpdateCounter = s.ticks + 20;
        } else if (health > this.playerHealth && s.hurtTime) {
            this.lastSystemTime = now;
            this.healthUpdateCounter = s.ticks + 10;
        }
        if (now - this.lastSystemTime > 1000L) {
            this.playerHealth = health;
            this.lastPlayerHealth = health;
            this.lastSystemTime = now;
        }
        this.playerHealth = health;
        return highlight;
    }

    void hearts(ItemHudState s, Style st, int accent, float h, float dt, float speed) {
        boolean themed;
        if (this.heartsA <= 0.01f) {
            return;
        }
        int health = MathHelper.func_76123_f((float)s.health);
        boolean highlight = this.flash(s, health);
        int healthLast = this.lastPlayerHealth;
        float top = h - this.base.value;
        float left = this.heartsX.value;
        float alpha = Easing.outCubic(this.heartsA);
        if (st.icons == 2) {
            this.healthBar(s, st, health, left, top, alpha, highlight, dt, speed);
            return;
        }
        float max = s.maxHealth;
        float absorb = s.absorption;
        int slots = MathHelper.func_76123_f((float)((max + absorb) / 2.0f));
        int rows = MathHelper.func_76123_f((float)((max + absorb) / 2.0f / 10.0f));
        int rowH = Math.max(10 - (rows - 2), 3);
        this.rand.setSeed((long)s.ticks * 312871L);
        float regenAt = s.regen ? (float)(s.ticks % 25) + s.partial : -10.0f;
        float absorbRemaining = absorb;
        boolean bl = themed = st.icons == 1 && HudIcons.ready(Math.round(9.0f * Ui.px));
        int status = s.poison ? -8535477 : (s.wither ? -11908526 : 0);
        WorldRenderer wr = ItemHudRenderer.begin(themed);
        for (int i = slots - 1; i >= 0; --i) {
            int fill;
            float d;
            int row = MathHelper.func_76123_f((float)((float)(i + 1) / 10.0f)) - 1;
            float x = left + (float)(i % 10 * 8);
            float y = top - (float)(row * rowH);
            if (health <= 4 && st.shake) {
                y += (float)this.rand.nextInt(2);
            }
            if ((d = Math.abs((float)i - regenAt)) < 1.0f) {
                y -= 2.0f * (1.0f - d);
            }
            boolean gold = false;
            if (absorbRemaining > 0.0f) {
                gold = true;
                fill = absorbRemaining == absorb && absorb % 2.0f == 1.0f ? 1 : 2;
                absorbRemaining -= 2.0f;
            } else {
                int n = i * 2 + 1 < health ? 2 : (fill = i * 2 + 1 == health ? 1 : 0);
            }
            if (i < this.heartFill.length) {
                if (fill < this.heartFill[i] && speed > 0.0f) {
                    this.ghostFill[i] = this.heartFill[i];
                    this.heartGhost[i] = 0.0f;
                } else if (fill > this.heartFill[i] && speed > 0.0f) {
                    this.heartPop[i] = 0.0f;
                }
                this.heartFill[i] = fill;
                this.heartGhost[i] = Math.min(1.0f, this.heartGhost[i] + dt * speed / 0.3f);
                this.heartPop[i] = Math.min(1.0f, this.heartPop[i] + dt * speed / 0.28f);
            }
            if (themed) {
                float sz;
                HudIcons.Icon shape = st.heartShape;
                int fillColor = status != 0 ? status : st.heartRow[i % 10];
                ItemHudRenderer.slot(wr, st, shape, x, y, 9.0f, alpha, highlight);
                if (s.hardcore) {
                    HudIcons.quad(wr, shape, HudIcons.Layer.RIM, x - 0.6f, y - 0.6f, 10.2f, 0.0f, 1.0f, ColorUtil.mulAlpha(-1, alpha * 0.6f));
                }
                if (highlight && i * 2 + 1 <= healthLast && fill < 2) {
                    float to = i * 2 + 1 < healthLast ? 1.0f : 0.5f;
                    HudIcons.quad(wr, shape, HudIcons.Layer.FILL, x, y, 9.0f, 0.0f, to, ColorUtil.mulAlpha(-1, alpha * 0.75f));
                }
                if (i < this.heartGhost.length && this.heartGhost[i] < 1.0f && this.ghostFill[i] > fill) {
                    float g = this.heartGhost[i];
                    sz = 9.0f * (1.0f - 0.35f * g);
                    float to = this.ghostFill[i] == 2 ? 1.0f : 0.5f;
                    ItemHudRenderer.filled(wr, st, shape, x + (9.0f - sz) / 2.0f, y + (9.0f - sz) / 2.0f, sz, 0.0f, to, fillColor, alpha * (1.0f - g));
                }
                if (fill <= 0) continue;
                float pp = i < this.heartPop.length && this.heartPop[i] < 1.0f ? 1.0f + 0.35f * (1.0f - Easing.outBack(this.heartPop[i], 2.0f)) : 1.0f;
                sz = 9.0f * pp;
                ItemHudRenderer.filled(wr, st, shape, x + (9.0f - sz) / 2.0f, y + (9.0f - sz) / 2.0f, sz, 0.0f, fill == 2 ? 1.0f : 0.5f, gold ? -10934 : fillColor, alpha);
                continue;
            }
            this.vanillaHeart(s, highlight, healthLast, health, i, fill, gold, absorbRemaining, x, y, alpha);
        }
        ItemHudRenderer.end(themed);
    }

    private static void slot(WorldRenderer wr, Style st, HudIcons.Icon icon, float x, float y, float size, float alpha, boolean flash) {
        HudIcons.quad(wr, icon, HudIcons.Layer.FILL, x, y, size, 0.0f, 1.0f, ColorUtil.mulAlpha(flash ? -637534209 : st.slot, alpha));
        HudIcons.quad(wr, icon, HudIcons.Layer.RIM, x, y, size, 0.0f, 1.0f, ColorUtil.mulAlpha(flash ? -1 : st.slotRim, alpha));
    }

    static void filled(WorldRenderer wr, Style st, HudIcons.Icon icon, float x, float y, float size, float from, float to, int color, float alpha) {
        int c = color | 0xFF000000;
        if (st.glow > 0.0f) {
            HudIcons.quad(wr, icon, HudIcons.Layer.GLOW, x, y, size, from, to, ColorUtil.mulAlpha(c, alpha * st.glow));
        }
        int top = ColorUtil.lerp(c, -1, st.lighten);
        HudIcons.quad(wr, icon, HudIcons.Layer.FILL, x, y, size, from, to, ColorUtil.mulAlpha(top, alpha), ColorUtil.mulAlpha(ItemHudRenderer.shade(c, 0.8f), alpha));
        if (HudIcons.hasDetail(icon)) {
            boolean bone = icon == HudIcons.Icon.FOOD_DRUMSTICK;
            int dt = bone ? -265242 : ColorUtil.withAlpha(ItemHudRenderer.shade(c, 0.7f), 0.8f);
            int db = bone ? -1517116 : ColorUtil.withAlpha(ItemHudRenderer.shade(c, 0.62f), 0.8f);
            HudIcons.quad(wr, icon, HudIcons.Layer.DETAIL, x, y, size, from, to, ColorUtil.mulAlpha(dt, alpha), ColorUtil.mulAlpha(db, alpha));
        }
        if (st.gloss > 0.0f) {
            HudIcons.quad(wr, icon, HudIcons.Layer.GLOSS, x, y, size, from, to, ColorUtil.mulAlpha(-1, alpha * st.gloss));
        }
        int rim = st.glassEdge ? -1275068417 : ColorUtil.withAlpha(ColorUtil.lerp(c, -1, 0.65f), 0.75f);
        HudIcons.quad(wr, icon, HudIcons.Layer.RIM, x, y, size, from, to, ColorUtil.mulAlpha(rim, alpha));
    }

    private static int shade(int c, float k) {
        int r = Math.round((float)(c >> 16 & 0xFF) * k);
        int g = Math.round((float)(c >> 8 & 0xFF) * k);
        int b = Math.round((float)(c & 0xFF) * k);
        return c & 0xFF000000 | r << 16 | g << 8 | b;
    }

    private void vanillaHeart(ItemHudState s, boolean highlight, int healthLast, int health, int i, int fill, boolean gold, float absorbLeft, float x, float y, float alpha) {
        int topV = 9 * (s.hardcore ? 5 : 0);
        int margin = 16 + (s.poison ? 36 : (s.wither ? 72 : 0));
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
        ItemHudRenderer.texture(x, y, highlight ? 25 : 16, topV, 9, 9, -90.0f);
        if (highlight) {
            if (i * 2 + 1 < healthLast) {
                ItemHudRenderer.texture(x, y, margin + 54, topV, 9, 9, -90.0f);
            } else if (i * 2 + 1 == healthLast) {
                ItemHudRenderer.texture(x, y, margin + 63, topV, 9, 9, -90.0f);
            }
        }
        if (gold) {
            ItemHudRenderer.texture(x, y, fill == 1 ? margin + 153 : margin + 144, topV, 9, 9, -90.0f);
        } else if (fill == 2) {
            ItemHudRenderer.texture(x, y, margin + 36, topV, 9, 9, -90.0f);
        } else if (fill == 1) {
            ItemHudRenderer.texture(x, y, margin + 45, topV, 9, 9, -90.0f);
        }
    }

    private void healthBar(ItemHudState s, Style st, int health, float left, float top, float alpha, boolean highlight, float dt, float speed) {
        float hw;
        float cap = Math.max(1.0f, s.maxHealth + s.absorption);
        float w = 81.0f;
        float bh = 7.0f;
        float y = top + 1.0f;
        if (this.ghostHealth < 0.0f || this.ghostHealth < s.health) {
            this.ghostHealth = s.health;
            this.ghostHold = 0.0f;
        } else if (this.ghostHealth > s.health) {
            this.ghostHold += dt;
            if (this.ghostHold > 0.4f || !st.damageTrail || speed <= 0.0f) {
                this.ghostHealth = Math.max(s.health, this.ghostHealth - dt * Math.max(4.0f, (this.ghostHealth - s.health) * 3.0f) * Math.max(0.5f, speed));
            }
        }
        int status = s.poison ? -8535477 : (s.wither ? -11908526 : 0);
        Ui.roundRect(left, y, w, bh, bh / 2.0f, ColorUtil.mulAlpha(st.slot, alpha));
        if (st.damageTrail && this.ghostHealth > s.health) {
            Ui.roundRect(left, y, w * this.ghostHealth / cap, bh, bh / 2.0f, ColorUtil.mulAlpha(-855638017, alpha * 0.55f));
        }
        if ((hw = w * Math.max(0.0f, s.health) / cap) > 0.5f) {
            int c0 = status != 0 ? status : st.heartRow[0];
            int c1 = status != 0 ? status : st.heartRow[9];
            Ui.gradientH(left, y, hw, bh, bh / 2.0f, ColorUtil.mulAlpha(c0 | 0xFF000000, alpha), ColorUtil.mulAlpha(c1 | 0xFF000000, alpha));
            Ui.roundRect(left, y, hw, bh / 2.0f, bh / 4.0f, ColorUtil.mulAlpha(-1, alpha * st.gloss * 0.5f));
        }
        if (s.absorption > 0.0f) {
            Ui.roundRect(left + hw, y, w * s.absorption / cap, bh, bh / 2.0f, ColorUtil.mulAlpha(-10934, alpha));
        }
        if (highlight) {
            Ui.roundRect(left, y, w, bh, bh / 2.0f, ColorUtil.mulAlpha(0x66FFFFFF, alpha));
        }
        if (s.hardcore) {
            Ui.outline(left, y, w, bh, bh / 2.0f, 1.0f / Ui.px, ColorUtil.mulAlpha(-1, alpha * 0.6f));
        }
        String n = health + " / " + Math.round(s.maxHealth) + (s.absorption > 0.0f ? " \u00a76+" + MathHelper.func_76123_f((float)s.absorption) : "");
        float size = 6.2f;
        float tw = Ui.width(n.replace("\u00a76", ""), size);
        Ui.text(n.replace("\u00a76", ""), left + (w - tw) / 2.0f, y + (bh - Ui.lineHeight(size)) / 2.0f, size, ColorUtil.mulAlpha(-1, alpha));
    }

    void armor(ItemHudState s, Style st, float h, float alpha0) {
        if (this.armorA <= 0.01f || s.armor <= 0) {
            return;
        }
        float alpha = Easing.outCubic(this.armorA) * alpha0;
        float left = this.armorX.value;
        float top = h - this.armorH.value;
        if (st.icons == 2) {
            ItemHudRenderer.thinBar(st, left, top + 3.0f, (float)s.armor / 20.0f, st.armorRow[0], alpha);
            return;
        }
        boolean themed = st.icons == 1 && HudIcons.ready(Math.round(9.0f * Ui.px));
        WorldRenderer wr = ItemHudRenderer.begin(themed);
        for (int i = 1; i < 20; i += 2) {
            int fill;
            float x = left + (float)((i - 1) / 2 * 8);
            int n = i < s.armor ? 2 : (fill = i == s.armor ? 1 : 0);
            if (themed) {
                ItemHudRenderer.slot(wr, st, st.armorShape, x, top, 9.0f, alpha, false);
                if (fill <= 0) continue;
                ItemHudRenderer.filled(wr, st, st.armorShape, x, top, 9.0f, 0.0f, fill == 2 ? 1.0f : 0.5f, st.armorRow[(i - 1) / 2], alpha);
                continue;
            }
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
            ItemHudRenderer.texture(x, top, fill == 2 ? 34 : (fill == 1 ? 25 : 16), 9, 9, 9, -90.0f);
        }
        ItemHudRenderer.end(themed);
    }

    void food(ItemHudState s, Style st, float h, float alpha0) {
        if (this.foodA <= 0.01f) {
            return;
        }
        float alpha = Easing.outCubic(this.foodA) * alpha0;
        float top = h - this.foodH.value;
        float r = this.rightEdge;
        if (st.icons == 2) {
            float w = 81.0f;
            Ui.roundRect(r - w, top + 2.0f, w, 5.0f, 2.5f, ColorUtil.mulAlpha(st.slot, alpha));
            float fw = w * (float)Math.max(0, s.food) / 20.0f;
            if (fw > 0.5f) {
                int c0 = s.hungerEffect ? -7617718 : st.foodRow[9];
                int c1 = s.hungerEffect ? -7617718 : st.foodRow[0];
                Ui.gradientH(r - fw, top + 2.0f, fw, 5.0f, 2.5f, ColorUtil.mulAlpha(c0 | 0xFF000000, alpha), ColorUtil.mulAlpha(c1 | 0xFF000000, alpha));
            }
            return;
        }
        boolean themed = st.icons == 1 && HudIcons.ready(Math.round(9.0f * Ui.px));
        this.rand.setSeed((long)s.ticks * 312871L + 7L);
        WorldRenderer wr = ItemHudRenderer.begin(themed);
        for (int i = 0; i < 10; ++i) {
            int fill;
            int idx = i * 2 + 1;
            float x = r - (float)(i * 8) - 9.0f;
            float y = top;
            if (s.saturation <= 0.0f && s.ticks % (s.food * 3 + 1) == 0) {
                y = top + (float)(this.rand.nextInt(3) - 1);
            }
            int n = idx < s.food ? 2 : (fill = idx == s.food ? 1 : 0);
            if (themed) {
                ItemHudRenderer.slot(wr, st, st.foodShape, x, y, 9.0f, alpha, false);
                if (fill <= 0) continue;
                int c = s.hungerEffect ? -7617718 : st.foodRow[i];
                ItemHudRenderer.filled(wr, st, st.foodShape, x, y, 9.0f, fill == 2 ? 0.0f : 0.5f, 1.0f, c, alpha);
                continue;
            }
            int icon = 16 + (s.hungerEffect ? 36 : 0);
            int bg = s.hungerEffect ? 13 : 0;
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
            ItemHudRenderer.texture(x, y, 16 + bg * 9, 27, 9, 9, -90.0f);
            if (fill == 2) {
                ItemHudRenderer.texture(x, y, icon + 36, 27, 9, 9, -90.0f);
                continue;
            }
            if (fill != 1) continue;
            ItemHudRenderer.texture(x, y, icon + 45, 27, 9, 9, -90.0f);
        }
        ItemHudRenderer.end(themed);
    }

    void mount(ItemHudState s, Style st, float h, float alpha0) {
        float alpha = Easing.outCubic(this.foodA) * alpha0;
        float top = h - this.foodH.value;
        float r = this.rightEdge;
        if (st.icons == 2) {
            float w = 81.0f;
            float frac = s.mountMax <= 0.0f ? 0.0f : Math.max(0.0f, s.mountHealth) / s.mountMax;
            Ui.roundRect(r - w, top + 1.0f, w, 7.0f, 3.5f, ColorUtil.mulAlpha(st.slot, alpha));
            if (frac > 0.0f) {
                Ui.roundRect(r - w * frac, top + 1.0f, w * frac, 7.0f, 3.5f, ColorUtil.mulAlpha(-30116, alpha));
            }
            return;
        }
        int health = (int)Math.ceil(s.mountHealth);
        int hearts = Math.min(30, (int)(s.mountMax + 0.5f) / 2);
        boolean themed = st.icons == 1 && HudIcons.ready(Math.round(9.0f * Ui.px));
        WorldRenderer wr = ItemHudRenderer.begin(themed);
        float y = top;
        int heart = 0;
        while (hearts > 0) {
            int rowCount = Math.min(hearts, 10);
            hearts -= rowCount;
            for (int i = 0; i < rowCount; ++i) {
                int fill;
                float x = r - (float)(i * 8) - 9.0f;
                int idx = i * 2 + 1 + heart;
                int n = idx < health ? 2 : (fill = idx == health ? 1 : 0);
                if (themed) {
                    ItemHudRenderer.slot(wr, st, st.heartShape, x, y, 9.0f, alpha, false);
                    if (fill <= 0) continue;
                    ItemHudRenderer.filled(wr, st, st.heartShape, x, y, 9.0f, 0.0f, fill == 2 ? 1.0f : 0.5f, -30116, alpha);
                    continue;
                }
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
                ItemHudRenderer.texture(x, y, 52, 9, 9, 9, -90.0f);
                if (fill == 2) {
                    ItemHudRenderer.texture(x, y, 88, 9, 9, 9, -90.0f);
                    continue;
                }
                if (fill != 1) continue;
                ItemHudRenderer.texture(x, y, 97, 9, 9, 9, -90.0f);
            }
            y -= 10.0f;
            heart += 20;
        }
        ItemHudRenderer.end(themed);
    }

    void air(ItemHudState s, Style st, float h, float alpha0) {
        if (this.airA <= 0.01f || !s.underwater) {
            return;
        }
        float alpha = Easing.outCubic(this.airA) * alpha0;
        float top = h - this.airH.value;
        float r = this.rightEdge;
        if (st.icons == 2) {
            ItemHudRenderer.thinBar(st, r - 81.0f, top + 3.0f, (float)Math.max(0, s.air) / 300.0f, st.airRow[0], alpha);
            return;
        }
        int full = MathHelper.func_76143_f((double)((double)(s.air - 2) * 10.0 / 300.0));
        int partial = MathHelper.func_76143_f((double)((double)s.air * 10.0 / 300.0)) - full;
        boolean themed = st.icons == 1 && HudIcons.ready(Math.round(9.0f * Ui.px));
        WorldRenderer wr = ItemHudRenderer.begin(themed);
        for (int i = 0; i < full + partial; ++i) {
            float x = r - (float)(i * 8) - 9.0f;
            if (themed) {
                ItemHudRenderer.filled(wr, st, i < full ? HudIcons.Icon.BUBBLE : HudIcons.Icon.BUBBLE_POP, x, top, 9.0f, 0.0f, 1.0f, st.airRow[Math.min(9, i)], alpha);
                continue;
            }
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
            ItemHudRenderer.texture(x, top, i < full ? 16 : 25, 18, 9, 9, -90.0f);
        }
        ItemHudRenderer.end(themed);
    }

    private static void thinBar(Style st, float x, float y, float frac, int color, float alpha) {
        float w = 81.0f;
        Ui.roundRect(x, y, w, 3.0f, 1.5f, ColorUtil.mulAlpha(st.slot, alpha));
        float fw = w * Easing.clamp01(frac);
        if (fw > 0.5f) {
            Ui.roundRect(x, y, fw, 3.0f, 1.5f, ColorUtil.mulAlpha(color | 0xFF000000, alpha));
        }
    }

    void xp(ItemHudState s, Style st, HudLook look, int accent, float w, float h, float dt, float speed) {
        float alpha;
        if (!s.xpShown && !s.horse) {
            return;
        }
        float left = (float)((int)w / 2) - 91.0f;
        float top = h - 29.0f;
        float f = alpha = s.horse ? 1.0f : Easing.outCubic(this.xpA);
        if (s.horse) {
            if (st.xpThemed) {
                float y = top + 1.0f;
                Ui.roundRect(left, y, 182.0f, 3.0f, 1.5f, -1728053248);
                float fw = 182.0f * Easing.clamp01(s.jump);
                if (fw > 0.5f) {
                    Ui.gradientH(left, y, fw, 3.0f, 1.5f, -10934, -30147);
                }
            } else {
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                ItemHudRenderer.texture(left, top, 0, 84, 182, 5, -90.0f);
                int filled = (int)(s.jump * 183.0f);
                if (filled > 0) {
                    ItemHudRenderer.texture(left, top, 0, 89, filled, 5, -90.0f);
                }
            }
            return;
        }
        float target = (float)s.level + s.xp;
        if (this.xpShown < 0.0f || speed <= 0.0f || Math.abs(target - this.xpShown) > 3.0f) {
            this.xpShown = target;
        } else {
            this.xpShown = Easing.approach(this.xpShown, target, 9.0f * speed, dt);
            if (Math.abs(this.xpShown - target) < 5.0E-4f) {
                this.xpShown = target;
            }
        }
        if (this.lastLevel >= 0 && s.level > this.lastLevel && speed > 0.0f) {
            for (int i = 0; i < this.sparkX.length; ++i) {
                this.sparkX[i] = (float)Math.random();
                this.sparkT[i] = -((float)Math.random()) * 0.15f;
            }
        }
        this.lastLevel = s.level;
        float frac = this.xpShown - (float)Math.floor(this.xpShown);
        if (target - this.xpShown < 1.0E-4f && s.xp >= 0.9999f) {
            frac = 1.0f;
        }
        if (alpha > 0.01f) {
            if (st.xpThemed) {
                float y = top + 1.0f;
                Ui.roundRect(left, y, 182.0f, 3.0f, 1.5f, ColorUtil.mulAlpha(-1728053248, alpha));
                float fw = 182.0f * frac;
                if (fw > 0.5f) {
                    int a = accent | 0xFF000000;
                    Ui.gradientH(left, y, fw, 3.0f, 1.5f, ColorUtil.mulAlpha(a, alpha), ColorUtil.mulAlpha(ColorUtil.lerp(a, -1, 0.4f), alpha));
                }
                for (int i = 0; i < this.sparkX.length; ++i) {
                    if (!(this.sparkT[i] < 0.6f)) continue;
                    int n = i;
                    this.sparkT[n] = this.sparkT[n] + dt * speed;
                    float t = Math.max(0.0f, this.sparkT[i]) / 0.6f;
                    if (!(this.sparkT[i] > 0.0f)) continue;
                    Ui.glow(left + 182.0f * this.sparkX[i], y + 1.5f - 7.0f * t, 6.0f * (1.0f - t), ColorUtil.mulAlpha(-1, (1.0f - t) * alpha));
                }
            } else {
                Minecraft.func_71410_x().func_110434_K().func_110577_a(Gui.field_110324_m);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
                ItemHudRenderer.texture(left, top, 0, 64, 182, 5, -90.0f);
                int filled = (int)(frac * 183.0f);
                if (filled > 0) {
                    ItemHudRenderer.texture(left, top, 0, 69, filled, 5, -90.0f);
                }
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            }
        }
        if (!st.hideLevel && s.level > 0) {
            String text = String.valueOf(s.level);
            float y = h - 35.0f + (st.hideXp ? 5.0f : 0.0f);
            if (st.xpThemed) {
                float size = 7.2f;
                float tw = Ui.width(text, size);
                float pw = tw + 8.0f;
                float ph = 9.0f;
                float px = (w - pw) / 2.0f;
                float py = y - 0.5f;
                if (st.centered && !st.hideXp) {
                    px = left - pw - 3.0f;
                    py = top + 2.5f - ph / 2.0f;
                }
                Ui.roundRect(px, py, pw, ph, ph / 2.0f, look.bg(0.9f));
                Ui.text(text, px + 4.0f, py + (ph - Ui.lineHeight(size)) / 2.0f, size, -8323296);
            } else {
                FontRenderer fr = ItemHudRenderer.font();
                int x = (int)((w - (float)fr.func_78256_a(text)) / 2.0f);
                int iy = (int)y;
                fr.func_78276_b(text, x + 1, iy, 0);
                fr.func_78276_b(text, x - 1, iy, 0);
                fr.func_78276_b(text, x, iy + 1, 0);
                fr.func_78276_b(text, x, iy - 1, 0);
                fr.func_78276_b(text, x, iy, 8453920);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            }
        }
    }

    static void itemName(String name, HudLook look, float w, float bottom, float alpha) {
        if (alpha <= 0.02f) {
            return;
        }
        float tw = HudFont.width(name);
        float pw = tw + 12.0f;
        float ph = 12.0f;
        float x = (w - pw) / 2.0f;
        float y = bottom - ph;
        HudPanel.background(x, y, pw, ph, ph / 2.0f, look, alpha);
        HudFont.setOnLight(look.colors.light);
        HudFont.draw(name, x + 6.0f, y + 2.0f, ColorUtil.mulAlpha(look.colors.text | 0xFF000000, alpha), false);
        HudFont.setOnLight(false);
        HudPanel.foreground(x, y, pw, ph, ph / 2.0f, look, alpha);
    }

    private static WorldRenderer begin(boolean themed) {
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)0);
        if (!themed) {
            Minecraft.func_71410_x().func_110434_K().func_110577_a(Gui.field_110324_m);
            return null;
        }
        GlStateManager.func_179098_w();
        GlStateManager.func_179144_i((int)HudIcons.texture());
        WorldRenderer wr = Tessellator.func_178181_a().func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181709_i);
        return wr;
    }

    private static void end(boolean themed) {
        if (themed) {
            Tessellator.func_178181_a().func_78381_a();
        }
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Minecraft.func_71410_x().func_110434_K().func_110577_a(Gui.field_110324_m);
    }

    static void texture(float x, float y, int u, int v, int w, int h, float z) {
        float f = 0.00390625f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)x, (double)(y + (float)h), (double)z).func_181673_a((double)((float)u * f), (double)((float)(v + h) * f)).func_181675_d();
        wr.func_181662_b((double)(x + (float)w), (double)(y + (float)h), (double)z).func_181673_a((double)((float)(u + w) * f), (double)((float)(v + h) * f)).func_181675_d();
        wr.func_181662_b((double)(x + (float)w), (double)y, (double)z).func_181673_a((double)((float)(u + w) * f), (double)((float)v * f)).func_181675_d();
        wr.func_181662_b((double)x, (double)y, (double)z).func_181673_a((double)((float)u * f), (double)((float)v * f)).func_181675_d();
        tess.func_78381_a();
    }

    void reset() {
        this.xpShown = -1.0f;
        this.lastLevel = -1;
        this.ghostHealth = -1.0f;
        this.lastSelected = -1;
        Arrays.fill(this.heartFill, 0);
    }

    static final class Style {
        boolean themed = true;
        boolean dividers = true;
        boolean selectionGlow;
        boolean modFontCounts = true;
        boolean roundedDurability = true;
        boolean hideHearts;
        boolean hideFood;
        boolean hideXp;
        boolean hideLevel;
        boolean hideArmor;
        boolean hideAir;
        boolean centered;
        int icons = 1;
        HudIcons.Icon heartShape = HudIcons.Icon.HEART;
        HudIcons.Icon foodShape = HudIcons.Icon.FOOD_DRUMSTICK;
        HudIcons.Icon armorShape = HudIcons.Icon.ARMOR_SHIELD;
        int heartColor = -50354;
        final int[] heartRow = Style.row(-50354);
        final int[] foodRow = Style.row(-875952);
        final int[] armorRow = Style.row(-2235414);
        final int[] airRow = Style.row(-6301441);
        int slot = -1726736352;
        int slotRim = 0x2EFFFFFF;
        float gloss = 0.45f;
        float lighten = 0.28f;
        float glow = 0.42f;
        boolean glassEdge;
        boolean shake = true;
        boolean xpThemed = true;
        boolean animate = true;
        boolean instant;
        boolean lift = true;
        boolean damageTrail = true;
        float bgOpacity = 1.0f;

        Style() {
        }

        private static int[] row(int c) {
            int[] r = new int[10];
            Arrays.fill(r, c);
            return r;
        }
    }
}


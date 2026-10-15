/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.ColorWidget;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ItemListSetting;
import com.furiah.visuals.setting.ItemRulesSetting;
import com.furiah.visuals.setting.PresetSetting;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class ItemRulesWidget
extends Widget {
    private static final float HEAD = 26.0f;
    private static final float ROW = 28.0f;
    private final ItemRulesSetting setting;
    private boolean expanded;
    private float open;
    private float turn;
    private final Pill add = new Pill();
    private final Map<ItemRulesSetting.Rule, ColorWidget> pickers = new IdentityHashMap<ItemRulesSetting.Rule, ColorWidget>();
    private ItemRulesSetting.Rule picking;
    private ColorWidget active;
    private String status;
    private long statusUntil;
    private static final int MAX = 32;
    private final float[] rowY = new float[32];
    private final float[] lookX = new float[32];
    private final float[] lookW = new float[32];
    private final float[] colorX = new float[32];
    private final float[] colorW = new float[32];
    private float removeX;
    private int rows;

    public ItemRulesWidget(ItemRulesSetting setting) {
        this.setting = setting;
    }

    private float bodyHeight() {
        List<ItemRulesSetting.Rule> rules = this.setting.get();
        float h = 6.0f;
        h += rules.isEmpty() ? 18.0f : (float)rules.size() * 28.0f;
        if (this.picking != null && rules.contains(this.picking)) {
            h += this.picker(this.picking).height() + 6.0f;
        }
        return h + 20.0f + 6.0f;
    }

    @Override
    public float height() {
        return 26.0f + this.open * this.bodyHeight();
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private ColorWidget picker(ItemRulesSetting.Rule rule) {
        ColorWidget c = this.pickers.get(rule);
        if (c == null && rule.getColor() != null) {
            c = new ColorWidget(rule.getColor());
            c.setExpanded(true);
            this.pickers.put(rule, c);
        }
        return c;
    }

    private static String lookLabel(PresetSetting presets, String id) {
        if (id == null) {
            return "Keep look";
        }
        for (PresetSetting.Chip chip : presets.chips()) {
            if (!chip.id.equals(id)) continue;
            return chip.name;
        }
        return "Missing preset";
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        List<ItemRulesSetting.Rule> rules = this.setting.get();
        if (!(this.picking == null || rules.contains(this.picking) && this.picking.getColor() != null)) {
            this.picking = null;
        }
        boolean overHead = mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + 26.0f;
        this.animateHover(overHead, dt);
        this.open = Easing.approach(this.open, this.expanded ? 1.0f : 0.0f, 14.0f, dt);
        this.turn = Easing.approach(this.turn, this.expanded ? 1.0f : 0.0f, 16.0f, dt);
        if (this.hover > 0.01f) {
            Ui.roundRect(this.x - 6.0f, this.y + 1.0f, this.w + 12.0f, 24.0f, 6.0f, ColorUtil.mulAlpha(Theme.SURFACE_HOVER, this.hover));
        }
        Ui.textMiddle(this.setting.getLabel(), this.x, this.y + 13.0f, 10.0f, Theme.TEXT, false);
        float nw = Ui.width(this.setting.getLabel(), 10.0f);
        Ui.textMiddle("advanced", this.x + nw + 8.0f, this.y + 13.0f, 7.8f, Theme.TEXT_MUTED, false);
        String count = rules.isEmpty() ? "none" : rules.size() + (rules.size() == 1 ? " rule" : " rules");
        float cw = Ui.width(count, 8.2f);
        Ui.textMiddle(count, this.x + this.w - 18.0f - cw, this.y + 13.0f, 8.2f, rules.isEmpty() ? Theme.TEXT_MUTED : accent, false);
        ItemRulesWidget.chevron(this.x + this.w - 6.0f, this.y + 13.0f, this.turn, ColorUtil.lerp(Theme.TEXT_MUTED, accent, 0.4f + 0.6f * this.hover));
        if (this.open <= 0.01f) {
            return;
        }
        Ui.pushScissor(this.x - 8.0f, this.y + 26.0f, this.w + 16.0f, this.open * this.bodyHeight());
        Ui.pushAlpha(this.open);
        PresetSetting presets = this.setting.getPresets();
        float ry = this.y + 26.0f + 6.0f;
        this.rows = Math.min(32, rules.size());
        if (rules.isEmpty()) {
            Ui.text("No overrides yet: hold an item and click Add item in hand.", this.x, ry + 2.0f, 8.4f, Theme.TEXT_MUTED);
            ry += 18.0f;
        }
        for (int i = 0; i < this.rows; ++i) {
            ColorWidget c;
            ItemRulesSetting.Rule rule = rules.get(i);
            this.rowY[i] = ry;
            boolean overRow = mx >= this.x - 6.0f && mx < this.x + this.w + 6.0f && my >= ry && my < ry + 28.0f - 2.0f;
            Ui.surface(this.x, ry, this.w, 24.0f, 7.0f, overRow ? Theme.SURFACE_HOVER : Theme.SURFACE);
            ItemStack stack = ItemListSetting.stackOf(rule.item);
            Ui.item(stack, this.x + 5.0f, ry + 4.0f, 16.0f);
            this.removeX = this.x + this.w - 20.0f;
            Ui.textMiddle("\u00d7", this.removeX + 6.0f, ry + 12.0f - 0.5f, 9.4f, overRow && mx >= this.removeX ? Theme.DANGER : Theme.TEXT_MUTED, false);
            float right = this.removeX - 6.0f;
            if (rule.getColor() != null) {
                this.colorW[i] = 34.0f;
                this.colorX[i] = right - this.colorW[i];
                ItemRulesWidget.drawSwatch(rule, this.colorX[i], ry + 5.0f, this.colorW[i], 14.0f, rule == this.picking, accent);
            } else {
                String keep = "Keep colors";
                this.colorW[i] = Ui.width(keep, 8.2f) + 14.0f;
                this.colorX[i] = right - this.colorW[i];
                boolean over = mx >= this.colorX[i] && mx < this.colorX[i] + this.colorW[i] && my >= ry && my < ry + 28.0f - 4.0f;
                Ui.roundRect(this.colorX[i], ry + 4.0f, this.colorW[i], 16.0f, 8.0f, over ? Theme.SURFACE_HOVER : Theme.PILL);
                Ui.textMiddle(keep, this.colorX[i] + 7.0f, ry + 12.0f, 8.2f, over ? Theme.TEXT : Theme.TEXT_DIM, false);
            }
            String look = ItemRulesWidget.lookLabel(presets, rule.getPreset());
            this.lookW[i] = Math.min(130.0f, Ui.width(look, 8.2f) + 22.0f);
            this.lookX[i] = this.colorX[i] - 6.0f - this.lookW[i];
            boolean overLook = mx >= this.lookX[i] && mx < this.lookX[i] + this.lookW[i] && my >= ry && my < ry + 28.0f - 4.0f;
            Ui.roundRect(this.lookX[i], ry + 4.0f, this.lookW[i], 16.0f, 8.0f, rule.getPreset() != null ? (overLook ? Theme.ACCENT_SOFT_HOVER : Theme.ACCENT_SOFT) : (overLook ? Theme.SURFACE_HOVER : Theme.PILL));
            Ui.textMiddle(Ui.ellipsize(look, 8.2f, this.lookW[i] - 18.0f, false), this.lookX[i] + 7.0f, ry + 12.0f, 8.2f, rule.getPreset() != null ? Theme.TEXT : Theme.TEXT_DIM, false);
            Ui.textMiddle("\u203a", this.lookX[i] + this.lookW[i] - 10.0f, ry + 11.5f, 9.0f, Theme.TEXT_MUTED, false);
            String name = stack != null ? stack.func_82833_r() : rule.item;
            Ui.textMiddle(Ui.ellipsize(name, 9.0f, this.lookX[i] - this.x - 34.0f, false), this.x + 27.0f, ry + 12.0f, 9.0f, Theme.TEXT, false);
            ry += 28.0f;
            if (rule != this.picking || (c = this.picker(rule)) == null) continue;
            c.x = this.x + 8.0f;
            c.y = ry;
            c.w = this.w - 16.0f;
            c.render(mx, my, dt, accent);
            ry += c.height() + 6.0f;
        }
        String label = "Add item in hand";
        this.add.layout(this.x, ry, label);
        this.add.draw(label, mx, my, dt, accent, true, Minecraft.func_71410_x().field_71439_g != null);
        if (this.status != null && ClientClock.millis() < this.statusUntil) {
            float sx = this.add.x + this.add.w + 10.0f;
            Ui.textMiddleHeavy(Ui.ellipsizeHeavy(this.status, 8.2f, this.x + this.w - sx), sx, ry + 10.0f, 8.2f, accent | 0xFF000000);
        }
        Ui.popAlpha();
        Ui.popScissor();
    }

    private static void drawSwatch(ItemRulesSetting.Rule rule, float sx, float sy, float sw, float sh, boolean picking, int accent) {
        int c0 = rule.getColor().getColor(0.0f);
        int c1 = rule.getColor().getColor(1.0f);
        if (rule.getColor().getEffectiveMode() == ColorSetting.Mode.STATIC) {
            Ui.roundRect(sx, sy, sw, sh, 4.5f, c0 | 0xFF000000);
        } else {
            Ui.gradientH(sx, sy, sw, sh, 4.5f, c0 | 0xFF000000, c1 | 0xFF000000);
        }
        Ui.outline(sx, sy, sw, sh, 4.5f, picking ? 1.1f : 0.8f, picking ? accent : Theme.OUTLINE_HOVER);
    }

    private static void chevron(float cx, float cy, float t, int color) {
        double angle = (double)t * Math.PI / 2.0;
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        for (int i = 0; i <= 6; ++i) {
            float k = (float)i / 6.0f;
            double along = 1.7600000000000002 - (double)k * 3.2 * 1.1 * 0.7071;
            double side = (double)k * 3.2 * 1.1 * 0.7071;
            for (int s = -1; s <= 1; s += 2) {
                Ui.circle((float)((double)cx + dx * along - dy * side * (double)s), (float)((double)cy + dy * along + dx * side * (double)s), 0.75f, color);
            }
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        ColorWidget c;
        if (!this.contains(mx, my)) {
            return false;
        }
        if (my < this.y + 26.0f) {
            if (button == 0) {
                this.expanded = !this.expanded;
            }
            return true;
        }
        if (this.open < 0.95f) {
            return true;
        }
        List<ItemRulesSetting.Rule> rules = this.setting.get();
        if (this.picking != null && (c = this.picker(this.picking)) != null && c.contains(mx, my)) {
            this.active = c;
            c.mouseDown(mx, my, button);
            return true;
        }
        for (int i = 0; i < this.rows && i < rules.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + 28.0f - 4.0f) continue;
            ItemRulesSetting.Rule rule = rules.get(i);
            if (mx >= this.removeX) {
                if (button == 0) {
                    this.setting.remove(rule);
                    this.pickers.remove(rule);
                }
            } else if (mx >= this.colorX[i] && mx < this.colorX[i] + this.colorW[i]) {
                if (button == 1 && rule.getColor() != null) {
                    this.setting.setColor(rule, false, 0);
                    this.pickers.remove(rule);
                } else if (button == 0) {
                    if (rule.getColor() == null) {
                        this.setting.setColor(rule, true, -11688193);
                        this.picking = rule;
                    } else {
                        this.picking = this.picking == rule ? null : rule;
                    }
                }
            } else if (mx >= this.lookX[i] && mx < this.lookX[i] + this.lookW[i]) {
                this.setting.cyclePreset(rule, button == 1 ? -1 : 1);
            }
            return true;
        }
        if (button == 0 && this.add.contains(mx, my)) {
            Minecraft mc = Minecraft.func_71410_x();
            ItemStack held = mc.field_71439_g == null ? null : mc.field_71439_g.func_70694_bm();
            String id = ItemListSetting.idOf(held);
            if (id == null) {
                this.say("Hold an item first");
            } else if (this.setting.find(id) != null) {
                this.say(held.func_82833_r() + " already has a rule");
            } else {
                this.setting.add(id);
                this.say("Added " + held.func_82833_r() + ": pick its look and colors");
            }
        }
        return true;
    }

    private void say(String message) {
        this.status = message;
        this.statusUntil = ClientClock.millis() + 3200L;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.active != null) {
            this.active.mouseDrag(mx, my);
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        if (this.active != null) {
            this.active.mouseUp(mx, my);
            if (!this.active.isFocused()) {
                this.active = null;
            }
        }
    }

    @Override
    public boolean isDragging() {
        return this.active != null && this.active.isDragging();
    }

    @Override
    public boolean keyTyped(char c, int key) {
        return this.active != null && this.active.keyTyped(c, key);
    }

    @Override
    public boolean isFocused() {
        return this.active != null && this.active.isFocused();
    }

    @Override
    public void unfocus() {
        if (this.active != null) {
            this.active.unfocus();
            this.active = null;
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (my < this.y + 26.0f) {
            return this.setting.getDescription() + (this.expanded ? "" : "  (click to open)");
        }
        List<ItemRulesSetting.Rule> rules = this.setting.get();
        for (int i = 0; i < this.rows && i < rules.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + 28.0f - 4.0f) continue;
            if (mx >= this.removeX) {
                return "Remove this rule";
            }
            if (mx >= this.colorX[i] && mx < this.colorX[i] + this.colorW[i]) {
                return rules.get(i).getColor() == null ? "Give this item its own colors" : "Edit this item's colors (right-click: back to the glow's colors)";
            }
            if (!(mx >= this.lookX[i]) || !(mx < this.lookX[i] + this.lookW[i])) continue;
            return "This item's look: a preset, or Keep look (click: next, right-click: previous)";
        }
        if (this.add.contains(mx, my)) {
            return "Makes a rule for the item you are holding";
        }
        return null;
    }
}


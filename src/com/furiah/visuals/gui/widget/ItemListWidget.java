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
import com.furiah.visuals.gui.search.SearchList;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.setting.ItemListSetting;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class ItemListWidget
extends Widget
implements SearchList {
    private static final float CHIP_H = 22.0f;
    private static final float GAP = 6.0f;
    private static final int MAX = 64;
    private final ItemListSetting setting;
    private final Pill add = new Pill();
    private final float[] chipX = new float[64];
    private final float[] chipY = new float[64];
    private final float[] chipW = new float[64];
    private final float[] chipHover = new float[64];
    private int count;
    private float chipsH;
    private String status;
    private long statusUntil;

    public ItemListWidget(ItemListSetting setting) {
        this.setting = setting;
    }

    @Override
    public float height() {
        return 24.0f + (this.count == 0 ? 16.0f : this.chipsH + 6.0f) + 4.0f;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    static String nameOf(String item) {
        ItemStack stack = ItemListSetting.stackOf(item);
        return stack != null ? stack.func_82833_r() : item;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Ui.textMiddle(this.setting.getLabel(), this.x, this.y + 10.0f, 10.0f, Theme.TEXT, false);
        String label = "Add item in hand";
        this.add.layout(this.x + this.w - (Ui.width(label, 8.8f) + 20.0f), this.y, label);
        this.add.draw(label, mx, my, dt, accent, true, Minecraft.func_71410_x().field_71439_g != null);
        if (this.status != null && ClientClock.millis() < this.statusUntil) {
            float sx = this.x + Ui.width(this.setting.getLabel(), 10.0f) + 12.0f;
            Ui.textMiddleHeavy(Ui.ellipsizeHeavy(this.status, 8.2f, this.add.x - sx - 8.0f), sx, this.y + 10.0f, 8.2f, accent | 0xFF000000);
        }
        List<String> items = this.setting.get();
        this.count = Math.min(64, items.size());
        float cy0 = this.y + 26.0f;
        if (this.count == 0) {
            Ui.text("No items yet: hold one and click Add item in hand.", this.x, cy0 + 2.0f, 8.4f, Theme.TEXT_MUTED);
            return;
        }
        float cx = this.x;
        float cy = cy0;
        for (int i = 0; i < this.count; ++i) {
            String name = ItemListWidget.nameOf(items.get(i));
            float cw = 30.0f + Ui.width(name, 8.8f) + 18.0f;
            if (cx > this.x && cx + cw > this.x + this.w) {
                cx = this.x;
                cy += 28.0f;
            }
            this.chipX[i] = cx;
            this.chipY[i] = cy;
            this.chipW[i] = cw;
            boolean over = mx >= cx && mx < cx + cw && my >= cy && my < cy + 22.0f;
            this.chipHover[i] = Easing.approach(this.chipHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(cx, cy, cw, 22.0f, 11.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.chipHover[i]));
            Ui.item(ItemListSetting.stackOf(items.get(i)), cx + 6.0f, cy + 3.0f, 16.0f);
            Ui.textMiddle(name, cx + 26.0f, cy + 11.0f, 8.8f, Theme.TEXT, false);
            Ui.textMiddle("\u00d7", cx + cw - 13.0f, cy + 11.0f - 0.5f, 9.0f, ColorUtil.lerp(Theme.TEXT_MUTED, Theme.DANGER, this.chipHover[i]), false);
            cx += cw + 6.0f;
        }
        this.chipsH = cy - cy0 + 22.0f;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        if (button == 0 && this.add.contains(mx, my)) {
            Minecraft mc = Minecraft.func_71410_x();
            ItemStack held = mc.field_71439_g == null ? null : mc.field_71439_g.func_70694_bm();
            String id = ItemListSetting.idOf(held);
            if (id == null) {
                this.say("Hold an item first");
            } else {
                this.say(this.setting.add(id) ? "Added " + held.func_82833_r() : held.func_82833_r() + " is already in the list");
            }
            return true;
        }
        List<String> items = this.setting.get();
        for (int i = 0; i < this.count && i < items.size(); ++i) {
            if (button != 0 || !(mx >= this.chipX[i] + this.chipW[i] - 22.0f) || !(mx < this.chipX[i] + this.chipW[i]) || !(my >= this.chipY[i]) || !(my < this.chipY[i] + 22.0f)) continue;
            this.setting.remove(items.get(i));
            return true;
        }
        return true;
    }

    private void say(String message) {
        this.status = message;
        this.statusUntil = ClientClock.millis() + 3000L;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (this.add.contains(mx, my)) {
            return "Adds the item you are holding";
        }
        return this.contains(mx, my) && my < this.y + 22.0f ? this.setting.getDescription() : null;
    }

    @Override
    public void searchItems(SearchList.Items out) {
        for (String item : this.setting.get()) {
            out.item(item, ItemListWidget.nameOf(item), null, new String[0]);
        }
    }

    @Override
    public void searchFilter(Set<Object> keys) {
    }

    @Override
    public float reveal(Object key) {
        List<String> items = this.setting.get();
        for (int i = 0; i < this.count && i < items.size(); ++i) {
            if (!items.get(i).equals(key)) continue;
            return this.chipY[i] - this.y;
        }
        return 0.0f;
    }

    @Override
    public float revealHeight(Object key) {
        return 22.0f;
    }

    @Override
    public int searchVersion() {
        return this.setting.get().hashCode();
    }
}


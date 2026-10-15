/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.ChipRow;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelSlotsSetting;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

final class WheelSlotsWidget
extends Widget {
    private static final float TITLE = 24.0f;
    private static final int MAX = 48;
    private static final ItemStack SWORD = new ItemStack(Items.field_151048_u);
    private final WeaponsModule module;
    private final WheelSlotsSetting setting;
    private final Pill add = new Pill();
    private final float[] rowY = new float[48];
    private final float[] rowHover = new float[48];
    private int rows;
    private int editing = -1;
    private float editorY;
    private int dragging = -1;
    private final ChipRow weapons = new ChipRow();
    private final ChipRow finishes = new ChipRow();
    private final List<String> weaponIds = new ArrayList<String>();
    private final List<String> finishIds = new ArrayList<String>();
    private String[] weaponLabels = new String[0];
    private String[] finishLabels = new String[0];
    private boolean[] weaponLit = new boolean[0];
    private boolean[] finishLit = new boolean[0];

    WheelSlotsWidget(WeaponsModule module, WheelSlotsSetting setting) {
        this.module = module;
        this.setting = setting;
    }

    private static float row() {
        return Density.compact() ? 22.0f : 28.0f;
    }

    private static float pageLine() {
        return 14.0f;
    }

    private boolean pageStarts(int index) {
        int per = this.module.wheel.perPage();
        return index > 0 && index % per == 0;
    }

    @Override
    public float height() {
        List<WheelSlotsSetting.Slot> slots = this.setting.get();
        if (this.editing >= slots.size()) {
            this.editing = -1;
        }
        float h = 24.0f + (slots.isEmpty() ? 20.0f : 0.0f);
        for (int i = 0; i < Math.min(48, slots.size()); ++i) {
            h += WheelSlotsWidget.row() + (this.pageStarts(i) ? WheelSlotsWidget.pageLine() : 0.0f);
            if (i != this.editing) continue;
            h += this.editorHeight() + 6.0f;
        }
        return h + 4.0f;
    }

    private float editorHeight() {
        this.layoutEditor(this.x + 10.0f, 0.0f, this.w - 20.0f);
        return 22.0f + this.weapons.height + 8.0f + (this.finishLabels.length > 0 ? 14.0f + this.finishes.height + 8.0f : 0.0f);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    private float removeX() {
        return this.x + this.w - 18.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        WeaponsModule.itemsAsThemselves = true;
        try {
            this.draw(mx, my, dt, accent);
        }
        finally {
            WeaponsModule.itemsAsThemselves = false;
        }
    }

    private void draw(float mx, float my, float dt, int accent) {
        List<WheelSlotsSetting.Slot> slots = this.setting.get();
        float ts = Density.text();
        Ui.textMiddle(this.setting.getLabel(), this.x, this.y + 10.0f, ts, Theme.TEXT, false);
        float nw = Ui.width(this.setting.getLabel(), ts);
        String label = "Add";
        this.add.layout(this.x + this.w - (Ui.width(label, 8.8f) + 20.0f), this.y, label);
        this.add.draw(label, mx, my, dt, accent, true, slots.size() < 48);
        String hint = slots.size() + " \u00b7 clockwise from the top \u00b7 drag to reorder";
        float room = this.add.x - this.x - nw - 18.0f;
        if (room > 40.0f) {
            Ui.textMiddle(Ui.ellipsize(hint, Density.small(), room, false), this.x + nw + 8.0f, this.y + 10.0f, Density.small(), Theme.TEXT_MUTED, false);
        }
        float ry = this.y + 24.0f;
        this.rows = Math.min(48, slots.size());
        if (slots.isEmpty()) {
            Ui.text("No slots: Add puts weapons on the wheel.", this.x, ry + 3.0f, 8.2f, Theme.TEXT_MUTED);
        }
        for (int i = 0; i < this.rows; ++i) {
            if (this.pageStarts(i)) {
                int page = i / this.module.wheel.perPage() + 1;
                String p = "Page " + page;
                float pw = Ui.width(p, 7.2f);
                Ui.rect(this.x, ry + WheelSlotsWidget.pageLine() / 2.0f, this.w / 2.0f - pw / 2.0f - 6.0f, 0.8f, Theme.OUTLINE);
                Ui.textMiddle(p, this.x + this.w / 2.0f - pw / 2.0f, ry + WheelSlotsWidget.pageLine() / 2.0f, 7.2f, Theme.TEXT_MUTED, false);
                Ui.rect(this.x + this.w / 2.0f + pw / 2.0f + 6.0f, ry + WheelSlotsWidget.pageLine() / 2.0f, this.w / 2.0f - pw / 2.0f - 6.0f, 0.8f, Theme.OUTLINE);
                ry += WheelSlotsWidget.pageLine();
            }
            this.rowY[i] = ry;
            this.drawRow(slots.get(i), i, ry, mx, my, dt, accent);
            ry += WheelSlotsWidget.row();
            if (i != this.editing) continue;
            this.editorY = ry;
            this.drawEditor(slots.get(i), ry, mx, my, dt, accent);
            ry += this.editorHeight() + 6.0f;
        }
    }

    private void drawRow(WheelSlotsSetting.Slot slot, int i, float ry, float mx, float my, float dt, int accent) {
        float fx;
        boolean open;
        float rh = WheelSlotsWidget.row() - 4.0f;
        boolean over = mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + rh;
        this.rowHover[i] = Easing.approach(this.rowHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
        boolean bl = open = i == this.editing;
        if (open || this.dragging == i) {
            Ui.roundRect(this.x, ry, this.w, rh, 7.0f, ColorUtil.lerp(Theme.ACCENT_FAINT, Theme.ACCENT_SOFT, this.rowHover[i]));
            Ui.accentOutline(this.x, ry, this.w, rh, 7.0f, this.dragging == i ? 1.4f : 0.9f, accent);
        } else {
            Ui.surface(this.x, ry, this.w, rh, 7.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, this.rowHover[i]));
        }
        float cy = ry + rh / 2.0f;
        int dots = ColorUtil.lerp(Theme.TEXT_MUTED, Theme.TEXT_DIM, this.rowHover[i]);
        for (int k = 0; k < 6; ++k) {
            Ui.circle(this.x + 8.0f + (float)(k % 2) * 3.6f, cy - 3.6f + (float)(k / 2) * 3.6f, 0.9f, dots);
        }
        int per = this.module.wheel.perPage();
        String num = String.valueOf(i % per + 1);
        Ui.textMiddle(num, this.x + 22.0f, cy, 7.4f, Theme.TEXT_MUTED, false);
        float ix = this.x + 34.0f;
        WeaponDef d = this.module.library.get(slot.weapon);
        float icon = Math.min(18.0f, rh - 2.0f);
        if (d == null) {
            Ui.circle(ix + icon / 2.0f, cy, icon * 0.35f, Theme.PILL);
        } else if (d.isVanilla()) {
            Ui.item(SWORD, ix + (icon - 16.0f) / 2.0f, cy - 8.0f, 16.0f);
        } else {
            float[] uv = this.module.iconOf(d, slot.finishOrNull());
            if (uv != null) {
                Ui.image((int)uv[0], ix, cy - icon / 2.0f, icon, icon, uv[1], uv[2], uv[3], uv[4], -1);
            } else {
                Ui.circle(ix + icon / 2.0f, cy, icon * 0.35f, Theme.PILL);
            }
        }
        String name = d == null ? "Missing: " + slot.weapon : d.name;
        WeaponOptions.Finish f = slot.finishOrNull();
        String finish = d == null || d.isVanilla() ? null : (f != null ? f.displayName : "its own finish");
        float tx = ix + icon + 8.0f;
        float end = this.removeX() - 10.0f;
        float size = Density.compact() ? 8.6f : 9.0f;
        String shown = Ui.ellipsize(name, size, end - tx, true);
        Ui.textMiddle(shown, tx, cy, size, d == null ? Theme.DANGER : Theme.TEXT, true);
        if (finish != null && end - (fx = tx + Ui.widthBold(shown, size) + 7.0f) > 30.0f) {
            Ui.textMiddle(Ui.ellipsize("\u00b7 " + finish, Density.small(), end - fx, false), fx, cy, Density.small(), f != null ? Theme.TEXT_DIM : Theme.TEXT_MUTED, false);
        }
        boolean overRemove = over && mx >= this.removeX();
        Ui.textMiddle("\u00d7", this.removeX() + 5.0f, cy - 0.5f, 9.4f, overRemove ? Theme.DANGER : Theme.TEXT_MUTED, false);
    }

    private void layoutEditor(float ex, float ey, float ew) {
        List<WheelSlotsSetting.Slot> slots = this.setting.get();
        if (this.editing < 0 || this.editing >= slots.size()) {
            this.weaponLabels = new String[0];
            this.finishLabels = new String[0];
            return;
        }
        WheelSlotsSetting.Slot slot = slots.get(this.editing);
        this.weaponIds.clear();
        ArrayList<String> labels = new ArrayList<String>();
        for (WeaponDef d : this.module.library.all()) {
            if (this.weaponIds.size() >= 47) break;
            this.weaponIds.add(d.id);
            labels.add(d.name);
        }
        this.weaponLabels = labels.toArray(new String[0]);
        this.weaponLit = new boolean[this.weaponLabels.length];
        for (int i = 0; i < this.weaponIds.size(); ++i) {
            this.weaponLit[i] = this.weaponIds.get(i).equals(slot.weapon);
        }
        this.weapons.layout(ex, ey + 8.0f + 14.0f, ew, this.weaponLabels, null);
        this.finishIds.clear();
        WeaponDef d = this.module.library.get(slot.weapon);
        if (d == null || d.isVanilla()) {
            this.finishLabels = new String[0];
            this.finishLit = new boolean[0];
            return;
        }
        ArrayList<String> fl = new ArrayList<String>();
        this.finishIds.add(null);
        fl.add("The Weapon's Own");
        for (String s : d.finishes) {
            WeaponOptions.Finish fin = WeaponOptions.Finish.of(s);
            if (fin == null || fin == WeaponOptions.Finish.CUSTOM || this.finishIds.contains(fin.name().toLowerCase(Locale.ROOT))) continue;
            this.finishIds.add(fin.name().toLowerCase(Locale.ROOT));
            fl.add(fin.displayName);
        }
        this.finishLabels = fl.toArray(new String[0]);
        this.finishLit = new boolean[this.finishLabels.length];
        for (int i = 0; i < this.finishIds.size(); ++i) {
            String id = this.finishIds.get(i);
            this.finishLit[i] = id == null ? slot.finish == null : id.equalsIgnoreCase(slot.finish);
        }
        this.finishes.layout(ex, ey + 8.0f + 14.0f + this.weapons.height + 8.0f + 14.0f, ew, this.finishLabels, null);
    }

    private void drawEditor(WheelSlotsSetting.Slot slot, float ey, float mx, float my, float dt, int accent) {
        float ex = this.x + 10.0f;
        float ew = this.w - 20.0f;
        this.layoutEditor(ex, ey, ew);
        float eh = this.editorHeight();
        this.layoutEditor(ex, ey, ew);
        Ui.roundRect(this.x + 4.0f, ey - 2.0f, this.w - 8.0f, eh, 7.0f, ColorUtil.mulAlpha(Theme.SURFACE, 0.7f));
        Ui.outline(this.x + 4.0f, ey - 2.0f, this.w - 8.0f, eh, 7.0f, 0.8f, Theme.OUTLINE);
        Ui.text("Weapon", ex, ey + 8.0f, 7.8f, Theme.TEXT_DIM);
        this.weapons.draw(this.weaponLabels, this.weaponLit, null, null, mx, my, dt, accent);
        if (this.finishLabels.length > 0) {
            Ui.text("Finish", ex, ey + 8.0f + 14.0f + this.weapons.height + 8.0f, 7.8f, Theme.TEXT_DIM);
            this.finishes.draw(this.finishLabels, this.finishLit, null, null, mx, my, dt, accent);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            return false;
        }
        List<WheelSlotsSetting.Slot> slots = this.setting.get();
        if (button == 0 && this.add.contains(mx, my)) {
            if (slots.size() >= 48) {
                ModSounds.gui(Sfx.ERROR);
                return true;
            }
            this.setting.add(new WheelSlotsSetting.Slot(this.module.selected(), null));
            this.editing = this.setting.size() - 1;
            ModSounds.gui(Sfx.CONFIRM);
            return true;
        }
        for (int i = 0; i < this.rows && i < slots.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + WheelSlotsWidget.row() - 4.0f) continue;
            if (button != 0) {
                return true;
            }
            if (mx >= this.removeX()) {
                this.setting.remove(i);
                if (this.editing == i) {
                    this.editing = -1;
                } else if (this.editing > i) {
                    --this.editing;
                }
                ModSounds.gui(Sfx.CLICK);
                return true;
            }
            if (mx < this.x + 18.0f) {
                this.dragging = i;
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            this.editing = this.editing == i ? -1 : i;
            ModSounds.gui(this.editing >= 0 ? Sfx.DROPDOWN : Sfx.CLICK);
            return true;
        }
        if (this.editing >= 0 && this.editing < slots.size() && my >= this.editorY && my < this.editorY + this.editorHeight() && button == 0) {
            this.layoutEditor(this.x + 10.0f, this.editorY, this.w - 20.0f);
            WheelSlotsSetting.Slot slot = slots.get(this.editing);
            int k = this.weapons.at(mx, my);
            if (k >= 0 && k < this.weaponIds.size()) {
                String weapon = this.weaponIds.get(k);
                String finish = slot.finish;
                WeaponDef d = this.module.library.get(weapon);
                if (finish != null && (d == null || d.isVanilla() || !d.finishes.contains(finish.toLowerCase(Locale.ROOT)))) {
                    finish = null;
                }
                this.setting.set(this.editing, new WheelSlotsSetting.Slot(weapon, finish));
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            int f = this.finishes.at(mx, my);
            if (f >= 0 && f < this.finishIds.size()) {
                this.setting.set(this.editing, new WheelSlotsSetting.Slot(slot.weapon, this.finishIds.get(f)));
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
        }
        return true;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging < 0) {
            return;
        }
        List<WheelSlotsSetting.Slot> slots = this.setting.get();
        int to = this.dragging;
        for (int i = 0; i < this.rows && i < slots.size(); ++i) {
            if (!(my >= this.rowY[i]) || !(my < this.rowY[i] + WheelSlotsWidget.row())) continue;
            to = i;
        }
        if (my < this.y + 24.0f) {
            to = 0;
        }
        if (to != this.dragging) {
            if (this.editing == this.dragging) {
                this.editing = to;
            }
            this.setting.move(this.dragging, to);
            this.dragging = to;
            ModSounds.gui(Sfx.SLIDER_TICK);
        }
    }

    @Override
    public void mouseUp(float mx, float my) {
        this.dragging = -1;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (this.add.contains(mx, my)) {
            return "A new slot at the end: the weapon whose card is selected (click it to change its weapon and finish)";
        }
        for (int i = 0; i < this.rows && i < this.setting.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + WheelSlotsWidget.row() - 4.0f) continue;
            if (mx >= this.removeX()) {
                return "Remove this slot";
            }
            if (mx < this.x + 18.0f) {
                return "Drag to move it round the wheel";
            }
            return i == this.editing ? "Close its weapon and finish" : "Change its weapon and finish";
        }
        return null;
    }

    void editForTest(int index) {
        this.editing = index;
    }
}


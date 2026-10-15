/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.EnumChatFormatting
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.weapons.ChipRow;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponRulesSetting;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

final class WeaponRulesWidget
extends Widget {
    private static final float TITLE = 26.0f;
    private static final float ROW = 30.0f;
    private static final float CELL = 21.0f;
    private static final int GRID_ROWS = 4;
    private static final int MAX = 32;
    private static final ItemStack SWORD = new ItemStack(Items.field_151048_u);
    private static final ItemStack AXE = new ItemStack(Items.field_151056_x);
    private static final ItemStack PICKAXE = new ItemStack(Items.field_151046_w);
    private static final ItemStack BOW = new ItemStack((Item)Items.field_151031_f);
    private static final ItemStack NAME_TAG = new ItemStack(Items.field_151057_cb);
    private final WeaponsModule module;
    private final WeaponRulesSetting setting;
    private final Pill add = new Pill();
    private final float[] rowY = new float[32];
    private final float[] rowHover = new float[32];
    private int rows;
    private WeaponRule editing;
    private float editorY;
    private float editorH;
    private int dragging = -1;
    private String status;
    private long statusUntil;
    private final ChipRow kinds = new ChipRow();
    private final ChipRow groups = new ChipRow();
    private final ChipRow damage = new ChipRow();
    private final ChipRow finishes = new ChipRow();
    private static final String[] KIND_LABELS = new String[]{"Item Group", "Specific Item", "Name Contains"};
    private static final String[] GROUP_LABELS = new String[]{WeaponRule.Group.SWORDS.displayName, WeaponRule.Group.AXES.displayName, WeaponRule.Group.TOOLS.displayName, WeaponRule.Group.BOWS.displayName};
    private final boolean[] kindLit = new boolean[3];
    private final boolean[] groupLit = new boolean[GROUP_LABELS.length];
    private String[] damageLabels = new String[0];
    private String[] finishLabels = new String[0];
    private boolean[] damageLit = new boolean[0];
    private boolean[] finishLit = new boolean[0];
    private final List<String> finishIds = new ArrayList<String>();
    private final Field search = new Field(40);
    private final Field name = new Field(48);
    private Field focused;
    private List<ItemStack> everything;
    private final List<ItemStack> found = new ArrayList<ItemStack>();
    private String foundFor;
    private float gridX;
    private float gridY;
    private float gridW;
    private int gridCols;
    private float gridScroll;
    private ItemStack gridHover;
    static String testEditor;
    private static final String BOW_DROPPED = "Bows only replace bows: this rule is back to Vanilla";

    WeaponRulesWidget(WeaponsModule module, WeaponRulesSetting setting) {
        this.module = module;
        this.setting = setting;
    }

    @Override
    public float height() {
        List<WeaponRule> rules = this.setting.get();
        if (this.editing != null && !rules.contains(this.editing)) {
            this.editing = null;
            this.focused = null;
        }
        float h = 26.0f + (rules.isEmpty() ? 20.0f : (float)Math.min(32, rules.size()) * 30.0f);
        if (this.editing != null) {
            h += this.editorHeight() + 6.0f;
        }
        return h + 4.0f;
    }

    private float editorHeight() {
        float h = 36.0f;
        switch (this.editing.kind) {
            case GROUP: {
                h += this.groups.height + 8.0f;
                break;
            }
            case ITEM: {
                h += Math.max(18.0f, this.damage.height - 1.0f) + 8.0f + 84.0f + 8.0f;
                break;
            }
            default: {
                h += 26.0f;
            }
        }
        WeaponDef d = this.module.library.get(this.editing.weapon);
        if (d != null && !d.isVanilla()) {
            h += 16.0f + this.finishes.height + 8.0f;
        }
        return h;
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible() && !this.module.editing();
    }

    private float removeX() {
        return this.x + this.w - 20.0f;
    }

    private float weaponW() {
        return Math.min(180.0f, this.w * 0.38f);
    }

    private float weaponX() {
        return this.removeX() - 6.0f - this.weaponW();
    }

    private float targetX() {
        return this.x + 42.0f;
    }

    private float targetEnd() {
        return this.weaponX() - 18.0f;
    }

    private void applyTestEditor() {
        String kind = testEditor;
        testEditor = null;
        WeaponRule r = this.setting.selectedRule();
        if (kind.equals("close") || r == null) {
            this.editing = null;
            this.unfocus();
            return;
        }
        if (kind.equals("item")) {
            this.setting.setItem(r, "minecraft:diamond_sword", -1);
            this.search.text = "sword";
            this.foundFor = null;
        } else if (kind.equals("name")) {
            this.setting.setName(r, "katana");
        } else if (r.kind != WeaponRule.Kind.GROUP) {
            this.setting.setGroup(r, WeaponRule.Group.SWORDS);
        }
        this.editing = r;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        if (testEditor != null) {
            this.applyTestEditor();
        }
        WeaponsModule.itemsAsThemselves = true;
        try {
            this.draw(mx, my, dt, accent);
        }
        finally {
            WeaponsModule.itemsAsThemselves = false;
        }
    }

    private void draw(float mx, float my, float dt, int accent) {
        List<WeaponRule> rules = this.setting.get();
        Ui.textMiddle(this.setting.getName(), this.x, this.y + 11.0f, 10.0f, Theme.TEXT, false);
        float nw = Ui.width(this.setting.getName(), 10.0f);
        Ui.textMiddle("the first rule that matches wins \u00b7 drag to reorder", this.x + nw + 8.0f, this.y + 11.0f, 7.4f, Theme.TEXT_MUTED, false);
        String label = "Add Rule";
        this.add.layout(this.x + this.w - (Ui.width(label, 8.8f) + 20.0f), this.y + 1.0f, label);
        this.add.draw(label, mx, my, dt, accent, true, rules.size() < 32);
        if (this.status != null && ClientClock.millis() < this.statusUntil) {
            float sw = Ui.widthHeavy(this.status, 7.8f);
            Ui.textMiddleHeavy(this.status, this.add.x - 10.0f - sw, this.y + 11.0f, 7.8f, accent | 0xFF000000);
        }
        float ry = this.y + 26.0f;
        this.rows = Math.min(32, rules.size());
        if (rules.isEmpty()) {
            Ui.text("No rules: every item looks as your resource pack draws it. Add Rule to replace some.", this.x, ry + 3.0f, 8.2f, Theme.TEXT_MUTED);
        }
        int selected = this.setting.selected();
        for (int i = 0; i < this.rows; ++i) {
            WeaponRule r = rules.get(i);
            this.rowY[i] = ry;
            this.drawRow(r, i, i == selected, ry, mx, my, dt, accent);
            ry += 30.0f;
            if (r != this.editing) continue;
            this.editorY = ry;
            this.drawEditor(r, ry, mx, my, dt, accent);
            ry += this.editorHeight() + 6.0f;
        }
    }

    private void drawRow(WeaponRule r, int i, boolean selected, float ry, float mx, float my, float dt, int accent) {
        float rh = 26.0f;
        boolean over = mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + rh;
        this.rowHover[i] = Easing.approach(this.rowHover[i], over ? 1.0f : 0.0f, 16.0f, dt);
        if (selected) {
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
        Ui.item(this.targetIcon(r), this.x + 20.0f, cy - 8.0f, 16.0f);
        boolean overTarget = over && mx >= this.targetX() && mx < this.targetEnd();
        String target = r.targetLabel();
        if (r.kind == WeaponRule.Kind.NAME && r.text.trim().isEmpty()) {
            target = "Name contains\u2026 (type the text)";
        }
        Ui.textMiddle(Ui.ellipsize(target, 8.8f, this.targetEnd() - this.targetX() - 14.0f, false), this.targetX(), cy, 8.8f, overTarget || r == this.editing ? Theme.TEXT : ColorUtil.lerp(Theme.TEXT_DIM, Theme.TEXT, 0.6f), false);
        Ui.textMiddle(r == this.editing ? "\u2193" : "\u203a", this.targetEnd() - 8.0f, cy - 0.5f, 9.0f, r == this.editing || overTarget ? accent : Theme.TEXT_MUTED, false);
        Ui.textMiddle("\u2192", this.weaponX() - 13.0f, cy, 8.8f, Theme.TEXT_MUTED, false);
        WeaponDef d = this.module.library.get(r.weapon);
        float wx = this.weaponX();
        if (d == null) {
            Ui.textMiddle(Ui.ellipsize("Missing: " + r.weapon + " (Vanilla)", 8.4f, this.weaponW(), false), wx, cy, 8.4f, Theme.DANGER, false);
        } else {
            WeaponOptions.Finish f;
            if (d.isVanilla()) {
                Ui.item(this.targetIcon(r), wx, cy - 8.0f, 16.0f);
            } else {
                float[] icon = this.module.iconOf(d);
                if (icon != null) {
                    Ui.image((int)icon[0], wx - 1.0f, cy - 9.0f, 18.0f, 18.0f, icon[1], icon[2], icon[3], icon[4], -1);
                } else {
                    Ui.circle(wx + 8.0f, cy, 6.0f, Theme.PILL);
                }
            }
            String wn = d.name;
            if (r.finish != null && (f = WeaponOptions.Finish.of(r.finish)) != null) {
                wn = wn + " \u00b7 " + f.displayName;
            }
            Ui.textMiddle(Ui.ellipsize(wn, 8.8f, this.weaponW() - 22.0f, true), wx + 21.0f, cy, 8.8f, Theme.TEXT, true);
        }
        boolean overRemove = over && mx >= this.removeX();
        Ui.textMiddle("\u00d7", this.removeX() + 6.0f, cy - 0.5f, 9.4f, overRemove ? Theme.DANGER : Theme.TEXT_MUTED, false);
    }

    private ItemStack targetIcon(WeaponRule r) {
        switch (r.kind) {
            case GROUP: {
                return r.group == WeaponRule.Group.SWORDS ? SWORD : (r.group == WeaponRule.Group.AXES ? AXE : (r.group == WeaponRule.Group.BOWS ? BOW : PICKAXE));
            }
            case ITEM: {
                ItemStack s = r.stack();
                return s != null ? s : NAME_TAG;
            }
        }
        return NAME_TAG;
    }

    private void drawEditor(WeaponRule r, float ey, float mx, float my, float dt, int accent) {
        float ex = this.x + 10.0f;
        float ew = this.w - 20.0f;
        Ui.roundRect(this.x + 4.0f, ey - 2.0f, this.w - 8.0f, this.editorHeight(), 7.0f, ColorUtil.mulAlpha(Theme.SURFACE, 0.7f));
        Ui.outline(this.x + 4.0f, ey - 2.0f, this.w - 8.0f, this.editorHeight(), 7.0f, 0.8f, Theme.OUTLINE);
        float cy = ey + 8.0f;
        this.kindLit[0] = r.kind == WeaponRule.Kind.GROUP;
        this.kindLit[1] = r.kind == WeaponRule.Kind.ITEM;
        this.kindLit[2] = r.kind == WeaponRule.Kind.NAME;
        this.kinds.layout(ex, cy, ew, KIND_LABELS, null);
        this.kinds.draw(KIND_LABELS, this.kindLit, null, null, mx, my, dt, accent);
        cy += this.kinds.height + 8.0f;
        switch (r.kind) {
            case GROUP: {
                for (int i = 0; i < GROUP_LABELS.length; ++i) {
                    this.groupLit[i] = r.group == WeaponRule.Group.values()[i];
                }
                this.groups.layout(ex, cy, ew, GROUP_LABELS, null);
                this.groups.draw(GROUP_LABELS, this.groupLit, null, null, mx, my, dt, accent);
                cy += this.groups.height + 8.0f;
                break;
            }
            case ITEM: {
                float fieldW = Math.min(220.0f, ew * 0.45f);
                this.search.layout(ex, cy, fieldW);
                this.search.draw("Search items\u2026", mx, my, dt, accent);
                this.layoutDamage(r, ex + fieldW + 8.0f, cy - 1.0f, ew - fieldW - 8.0f);
                this.damage.draw(this.damageLabels, this.damageLit, null, null, mx, my, dt, accent);
                this.drawGrid(r, ex, cy += Math.max(18.0f, this.damage.height - 1.0f) + 8.0f, ew, mx, my, accent);
                cy += 92.0f;
                break;
            }
            default: {
                this.name.layout(ex, cy, Math.min(300.0f, ew));
                if (!this.name.focused) {
                    this.name.text = r.text;
                }
                this.name.draw("Text in the item's name (e.g. katana)", mx, my, dt, accent);
                Ui.textMiddle("case and color codes don't matter", ex + Math.min(300.0f, ew) + 8.0f, cy + 9.0f, 7.2f, Theme.TEXT_MUTED, false);
                cy += 26.0f;
            }
        }
        WeaponDef d = this.module.library.get(r.weapon);
        if (d != null && !d.isVanilla()) {
            Ui.text("Finish for this rule", ex, cy + 2.0f, 7.8f, Theme.TEXT_DIM);
            cy += 16.0f;
            this.finishIds.clear();
            ArrayList<String> labels = new ArrayList<String>();
            this.finishIds.add(null);
            labels.add("The Weapon's Own");
            for (String f : d.finishes) {
                WeaponOptions.Finish fin = WeaponOptions.Finish.of(f);
                if (fin == null || fin == WeaponOptions.Finish.CUSTOM) continue;
                this.finishIds.add(fin.name().toLowerCase(Locale.ROOT));
                labels.add(fin.displayName);
            }
            this.finishLabels = labels.toArray(new String[0]);
            this.finishLit = new boolean[this.finishLabels.length];
            for (int i = 0; i < this.finishIds.size(); ++i) {
                String id = this.finishIds.get(i);
                this.finishLit[i] = id == null ? r.finish == null : id.equalsIgnoreCase(r.finish);
            }
            this.finishes.layout(ex, cy, ew, this.finishLabels, null);
            this.finishes.draw(this.finishLabels, this.finishLit, null, null, mx, my, dt, accent);
        }
    }

    private void layoutDamage(WeaponRule r, float dx, float dy, float dw) {
        if (r.damage >= 0) {
            this.damageLabels = new String[]{"Any Damage", "Only Damage " + r.damage, "\u2212", "+"};
            this.damageLit = new boolean[]{false, true, false, false};
        } else {
            this.damageLabels = new String[]{"Any Damage", "Only One Damage"};
            this.damageLit = new boolean[]{true, false};
        }
        this.damage.layout(dx, dy, dw, this.damageLabels, null);
    }

    private List<ItemStack> everything() {
        if (this.everything == null) {
            this.everything = new ArrayList<ItemStack>();
            for (Item item : Item.field_150901_e) {
                ArrayList<ItemStack> subs = new ArrayList<ItemStack>();
                try {
                    item.func_150895_a(item, null, subs);
                }
                catch (RuntimeException e) {
                    subs.clear();
                }
                if (subs.isEmpty()) {
                    subs.add(new ItemStack(item));
                }
                this.everything.addAll(subs);
            }
        }
        return this.everything;
    }

    private void filter() {
        String q = this.search.text.trim().toLowerCase(Locale.ROOT);
        if (q.equals(this.foundFor)) {
            return;
        }
        this.foundFor = q;
        this.found.clear();
        this.gridScroll = 0.0f;
        for (ItemStack s : this.everything()) {
            String n;
            if (q.isEmpty()) {
                this.found.add(s);
                continue;
            }
            try {
                n = EnumChatFormatting.func_110646_a((String)s.func_82833_r());
            }
            catch (RuntimeException e) {
                n = null;
            }
            Object id = Item.field_150901_e.func_177774_c((Object)s.func_77973_b());
            if ((n == null || !n.toLowerCase(Locale.ROOT).contains(q)) && (id == null || !id.toString().contains(q))) continue;
            this.found.add(s);
        }
    }

    private void drawGrid(WeaponRule r, float gx, float gy, float gw, float mx, float my, int accent) {
        this.filter();
        this.gridX = gx;
        this.gridY = gy;
        this.gridW = gw;
        this.gridCols = Math.max(4, (int)(gw / 21.0f));
        int total = (this.found.size() + this.gridCols - 1) / this.gridCols;
        this.gridScroll = Math.max(0.0f, Math.min(this.gridScroll, (float)Math.max(0, total - 4)));
        int first = (int)this.gridScroll;
        float gh = 84.0f;
        Ui.roundRect(gx - 2.0f, gy - 2.0f, (float)this.gridCols * 21.0f + 4.0f, gh + 4.0f, 5.0f, Theme.SURFACE);
        this.gridHover = null;
        if (this.found.isEmpty()) {
            Ui.text("No item matches.", gx + 4.0f, gy + 4.0f, 8.2f, Theme.TEXT_MUTED);
            return;
        }
        ItemStack current = r.kind == WeaponRule.Kind.ITEM ? r.stack() : null;
        for (int row = 0; row < 4; ++row) {
            int i;
            for (int col = 0; col < this.gridCols && (i = (first + row) * this.gridCols + col) < this.found.size(); ++col) {
                boolean isCurrent;
                ItemStack s = this.found.get(i);
                float cx = gx + (float)col * 21.0f;
                float cy = gy + (float)row * 21.0f;
                boolean over = mx >= cx && mx < cx + 21.0f && my >= cy && my < cy + 21.0f;
                boolean bl = isCurrent = current != null && current.func_77973_b() == s.func_77973_b() && (r.damage < 0 || r.damage == s.func_77952_i());
                if (isCurrent) {
                    Ui.roundRect(cx, cy, 20.0f, 20.0f, 4.0f, Theme.ACCENT_SOFT);
                    Ui.accentOutline(cx, cy, 20.0f, 20.0f, 4.0f, 0.9f, accent);
                } else if (over) {
                    Ui.roundRect(cx, cy, 20.0f, 20.0f, 4.0f, Theme.SURFACE_HOVER);
                }
                if (over) {
                    this.gridHover = s;
                }
                Ui.item(s, cx + 2.0f, cy + 2.0f, 16.0f);
            }
        }
        if (total > 4) {
            float bx = gx + (float)this.gridCols * 21.0f + 5.0f;
            float frac = 4.0f / (float)total;
            float by = gy + gh * (this.gridScroll / (float)total);
            Ui.roundRect(bx, gy, 2.5f, gh, 1.25f, Theme.TRACK);
            Ui.roundRect(bx, by, 2.5f, Math.max(8.0f, gh * frac), 1.25f, Theme.ACCENT_LINE);
        }
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (!this.contains(mx, my)) {
            if (this.focused != null) {
                this.unfocus();
            }
            return false;
        }
        List<WeaponRule> rules = this.setting.get();
        if (button == 0 && this.add.contains(mx, my)) {
            this.addRule();
            return true;
        }
        for (int i = 0; i < this.rows && i < rules.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + 30.0f - 4.0f) continue;
            WeaponRule r = rules.get(i);
            this.unfocus();
            if (button == 1) {
                return true;
            }
            if (mx >= this.removeX()) {
                this.setting.remove(i);
                if (r == this.editing) {
                    this.editing = null;
                }
                ModSounds.gui(Sfx.CLICK);
                return true;
            }
            this.setting.select(i);
            if (mx < this.x + 18.0f) {
                this.dragging = i;
                ModSounds.gui(Sfx.SELECT);
                return true;
            }
            if (mx >= this.targetX() && mx < this.targetEnd()) {
                this.editing = this.editing == r ? null : r;
                this.search.text = "";
                this.foundFor = null;
                ModSounds.gui(Sfx.DROPDOWN);
                return true;
            }
            if (mx >= this.weaponX() - 18.0f && this.module.library.get(r.weapon) != null) {
                this.module.select(r.weapon);
            }
            if (this.editing != null && this.editing != r) {
                this.editing = null;
            }
            ModSounds.gui(Sfx.SELECT);
            return true;
        }
        if (this.editing != null && my >= this.editorY && my < this.editorY + this.editorHeight()) {
            this.editorDown(this.editing, mx, my, button);
            return true;
        }
        this.unfocus();
        return true;
    }

    private void editorDown(WeaponRule r, float mx, float my, int button) {
        if (button != 0) {
            return;
        }
        int k = this.kinds.at(mx, my);
        if (k >= 0) {
            this.unfocus();
            if (k == 0 && r.kind != WeaponRule.Kind.GROUP) {
                if (this.setting.setGroup(r, r.group)) {
                    this.say(BOW_DROPPED);
                }
            } else if (k == 1 && r.kind != WeaponRule.Kind.ITEM) {
                ItemStack held = Minecraft.func_71410_x().field_71439_g == null ? null : Minecraft.func_71410_x().field_71439_g.func_70694_bm();
                ItemStack pick = held != null ? held : SWORD;
                Object id = Item.field_150901_e.func_177774_c((Object)pick.func_77973_b());
                if (this.setting.setItem(r, id == null ? "minecraft:diamond_sword" : id.toString(), -1)) {
                    this.say(BOW_DROPPED);
                }
            } else if (k == 2 && r.kind != WeaponRule.Kind.NAME) {
                this.setting.setName(r, r.text == null ? "" : r.text);
                this.focus(this.name);
                this.name.text = r.text;
            }
            ModSounds.gui(Sfx.SELECT);
            return;
        }
        int f = this.finishes.at(mx, my);
        if (f >= 0 && f < this.finishIds.size() && this.module.library.get(r.weapon) != null && !this.module.library.get(r.weapon).isVanilla()) {
            this.setting.setFinish(r, this.finishIds.get(f));
            ModSounds.gui(Sfx.SELECT);
            return;
        }
        switch (r.kind) {
            case GROUP: {
                int g = this.groups.at(mx, my);
                if (g >= 0) {
                    if (this.setting.setGroup(r, WeaponRule.Group.values()[g])) {
                        this.say(BOW_DROPPED);
                    }
                    ModSounds.gui(Sfx.SELECT);
                }
                return;
            }
            case ITEM: {
                if (this.search.contains(mx, my)) {
                    this.focus(this.search);
                    return;
                }
                int d = this.damage.at(mx, my);
                if (d >= 0) {
                    ItemStack s = r.stack();
                    int value = r.damage;
                    if (d == 0) {
                        value = -1;
                    } else if (d == 1) {
                        value = r.damage >= 0 ? r.damage : (s != null ? s.func_77952_i() : 0);
                    } else if (d == 2 && r.damage > 0) {
                        value = r.damage - 1;
                    } else if (d == 3 && r.damage >= 0) {
                        value = Math.min(Short.MAX_VALUE, r.damage + 1);
                    }
                    this.setting.setItem(r, r.item, value);
                    ModSounds.gui(Sfx.CLICK);
                    return;
                }
                if (this.gridHover != null && mx >= this.gridX && mx < this.gridX + (float)this.gridCols * 21.0f && my >= this.gridY && my < this.gridY + 84.0f) {
                    Object id = Item.field_150901_e.func_177774_c((Object)this.gridHover.func_77973_b());
                    if (id != null) {
                        int value;
                        int n = value = this.gridHover.func_77981_g() ? this.gridHover.func_77952_i() : -1;
                        if (this.setting.setItem(r, id.toString(), value)) {
                            this.say(BOW_DROPPED);
                        }
                        ModSounds.gui(Sfx.SELECT);
                    }
                    return;
                }
                this.unfocus();
                return;
            }
        }
        if (this.name.contains(mx, my)) {
            this.focus(this.name);
            this.name.text = r.text;
        } else {
            this.unfocus();
        }
    }

    private void focus(Field f) {
        if (this.focused != f) {
            ModSounds.gui(Sfx.CLICK);
        }
        this.focused = f;
        this.search.focused = f == this.search;
        this.name.focused = f == this.name;
        f.caret = 0.0f;
        f.all = false;
    }

    private void addRule() {
        WeaponRule r;
        ItemStack held;
        if (this.setting.get().size() >= 32) {
            ModSounds.gui(Sfx.ERROR);
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        ItemStack itemStack = held = mc.field_71439_g == null ? null : mc.field_71439_g.func_70694_bm();
        if (held != null && this.setting.match(held) == null) {
            Object id = Item.field_150901_e.func_177774_c((Object)held.func_77973_b());
            r = WeaponRule.item(id == null ? "minecraft:diamond_sword" : id.toString(), held.func_77981_g() ? held.func_77952_i() : -1, "vanilla");
            this.say("Added " + EnumChatFormatting.func_110646_a((String)held.func_82833_r()) + ": now Equip a weapon for it");
        } else {
            r = WeaponRule.name("", "vanilla");
            this.say("Added a rule: pick what it matches, then Equip a weapon");
        }
        this.setting.add(r);
        this.editing = r;
        this.search.text = "";
        this.foundFor = null;
        if (r.kind == WeaponRule.Kind.NAME) {
            this.name.text = "";
            this.focus(this.name);
        }
        ModSounds.gui(Sfx.CONFIRM);
    }

    private void say(String message) {
        this.status = message;
        this.statusUntil = ClientClock.millis() + 3500L;
    }

    @Override
    public void mouseDrag(float mx, float my) {
        if (this.dragging < 0) {
            return;
        }
        List<WeaponRule> rules = this.setting.get();
        int to = this.dragging;
        for (int i = 0; i < this.rows && i < rules.size(); ++i) {
            if (!(my >= this.rowY[i]) || !(my < this.rowY[i] + 30.0f)) continue;
            to = i;
        }
        if (my < this.y + 26.0f) {
            to = 0;
        }
        if (to != this.dragging) {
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
    public boolean mouseWheel(float mx, float my, int wheel) {
        if (!(this.editing != null && this.editing.kind == WeaponRule.Kind.ITEM && mx >= this.gridX && mx < this.gridX + this.gridW && my >= this.gridY && my < this.gridY + 84.0f)) {
            return false;
        }
        this.gridScroll -= (float)wheel / 120.0f;
        return true;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (this.focused == null || this.editing == null) {
            return false;
        }
        if (key == 1 || key == 28 || key == 156) {
            this.unfocus();
            return true;
        }
        if (this.focused.key(c, key) && this.focused == this.name && this.editing.kind == WeaponRule.Kind.NAME) {
            this.setting.setText(this.editing, this.name.text);
        }
        return true;
    }

    @Override
    public boolean isFocused() {
        return this.focused != null;
    }

    @Override
    public void unfocus() {
        this.focused = null;
        this.search.focused = false;
        this.name.focused = false;
    }

    @Override
    public String tooltip(float mx, float my) {
        if (!this.contains(mx, my)) {
            return null;
        }
        if (this.add.contains(mx, my)) {
            return "A new rule: for the item you hold if no rule covers it, else one to fill in";
        }
        List<WeaponRule> rules = this.setting.get();
        for (int i = 0; i < this.rows && i < rules.size(); ++i) {
            if (my < this.rowY[i] || my >= this.rowY[i] + 30.0f - 4.0f) continue;
            if (mx >= this.removeX()) {
                return "Remove this rule";
            }
            if (mx < this.x + 18.0f) {
                return "Drag to reorder: the first rule that matches wins";
            }
            if (mx >= this.targetX() && mx < this.targetEnd()) {
                return "What it matches: click to change it";
            }
            if (mx >= this.weaponX() - 18.0f) {
                return "The weapon it turns into: select a rule, then Equip a weapon card (click here to see this one's card)";
            }
            return i == this.setting.selected() ? "The selected rule: a card's Equip changes its weapon" : "Select this rule";
        }
        if (this.editing != null && this.gridHover != null) {
            Object id = Item.field_150901_e.func_177774_c((Object)this.gridHover.func_77973_b());
            return EnumChatFormatting.func_110646_a((String)this.gridHover.func_82833_r()) + "  (" + id + (this.gridHover.func_77981_g() ? ", damage " + this.gridHover.func_77952_i() : "") + ")";
        }
        if (this.editing != null && this.editing.kind == WeaponRule.Kind.ITEM && this.damage.at(mx, my) >= 0) {
            return "Any damage value, or only one (colors of wool, potion kinds, custom items)";
        }
        return null;
    }

    private static final class Field {
        static final float H = 18.0f;
        final int max;
        String text = "";
        boolean focused;
        boolean all;
        float caret;
        float fx;
        float fy;
        float fw;
        float focus;

        Field(int max) {
            this.max = max;
        }

        void layout(float x, float y, float w) {
            this.fx = x;
            this.fy = y;
            this.fw = w;
        }

        boolean contains(float mx, float my) {
            return mx >= this.fx && mx < this.fx + this.fw && my >= this.fy && my < this.fy + 18.0f;
        }

        void draw(String placeholder, float mx, float my, float dt, int accent) {
            this.caret += dt;
            this.focus = Easing.approach(this.focus, this.focused ? 1.0f : 0.0f, 16.0f, dt);
            Ui.surface(this.fx, this.fy, this.fw, 18.0f, 6.0f, ColorUtil.lerp(Theme.SURFACE, Theme.SURFACE_HOVER, Math.max(this.focus, this.contains(mx, my) ? 0.6f : 0.0f)));
            if (this.focus > 0.99f) {
                Ui.accentOutline(this.fx, this.fy, this.fw, 18.0f, 6.0f, 0.9f, accent);
            } else {
                Ui.outline(this.fx, this.fy, this.fw, 18.0f, 6.0f, 0.9f, ColorUtil.lerp(Theme.OUTLINE, accent | 0xFF000000, this.focus));
            }
            if (this.text.isEmpty() && !this.focused) {
                Ui.textMiddle(Ui.ellipsize(placeholder, 8.4f, this.fw - 14.0f, false), this.fx + 7.0f, this.fy + 9.0f, 8.4f, Theme.TEXT_MUTED, false);
                return;
            }
            String shown = this.text;
            while (!shown.isEmpty() && Ui.width(shown, 8.8f) > this.fw - 16.0f) {
                shown = shown.substring(1);
            }
            if (this.all && this.focused && !this.text.isEmpty()) {
                Ui.roundRect(this.fx + 6.0f, this.fy + 3.5f, Ui.width(shown, 8.8f) + 2.0f, 11.0f, 2.0f, Theme.ACCENT_SELECTION);
            }
            Ui.textMiddle(shown, this.fx + 7.0f, this.fy + 9.0f, 8.8f, Theme.TEXT, false);
            if (this.focused && !this.all && this.caret % 1.0f < 0.55f) {
                Ui.rect(this.fx + 7.0f + Ui.width(shown, 8.8f) + 1.0f, this.fy + 4.0f, 0.8f, 10.0f, Theme.TEXT);
            }
        }

        boolean key(char c, int key) {
            String add;
            this.caret = 0.0f;
            if (GuiScreen.func_175278_g((int)key)) {
                this.all = !this.text.isEmpty();
                return false;
            }
            if (key == 14) {
                this.text = this.all || this.text.isEmpty() ? "" : this.text.substring(0, this.text.length() - 1);
                this.all = false;
                ModSounds.key();
                return true;
            }
            if (GuiScreen.func_175279_e((int)key)) {
                add = GuiScreen.func_146277_j();
            } else if (c >= ' ' && c != '\u007f' && c != '\u00a7') {
                add = String.valueOf(c);
            } else {
                return false;
            }
            add = add.replace("\n", " ").replace("\r", "").replace("\u00a7", "");
            String next = (this.all ? "" : this.text) + add;
            this.text = next.length() > this.max ? next.substring(0, this.max) : next;
            this.all = false;
            ModSounds.key();
            return true;
        }
    }
}


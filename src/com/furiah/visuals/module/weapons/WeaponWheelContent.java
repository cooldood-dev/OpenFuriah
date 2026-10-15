/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.module.weapons.WeaponAssets;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponRule;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.module.weapons.WheelContent;
import com.furiah.visuals.module.weapons.WheelIcons;
import com.furiah.visuals.module.weapons.WheelSettings;
import com.furiah.visuals.module.weapons.WheelSlotsSetting;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;

final class WeaponWheelContent
implements WheelContent {
    private final WeaponsModule module;
    private final WheelSettings s;
    private final Map<WeaponRule, WheelSlotsSetting.Slot> previous = new WeakHashMap<WeaponRule, WheelSlotsSetting.Slot>();
    private WheelIcons icons;
    private final WheelIcons.Request[] requests = new WheelIcons.Request[32];
    private int requestCount;
    private final WheelIcons.Request center = new WheelIcons.Request();
    private final float[] uv = new float[4];
    private int litIndex = -1;

    WeaponWheelContent(WeaponsModule module, WheelSettings settings) {
        this.module = module;
        this.s = settings;
        for (int i = 0; i < this.requests.length; ++i) {
            this.requests[i] = new WheelIcons.Request();
        }
    }

    private WheelIcons icons() {
        if (this.icons == null) {
            this.icons = this.module.wheelIcons();
        }
        return this.icons;
    }

    List<WheelSlotsSetting.Slot> slots() {
        return this.s.slots.get();
    }

    private static ItemStack held() {
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        return p == null ? null : p.func_70694_bm();
    }

    WeaponRule targetRule() {
        return this.targetRule(false);
    }

    WeaponRule targetRule(boolean bow) {
        ItemStack held = WeaponWheelContent.held();
        WeaponRule r = this.module.rules.match(held);
        if (bow) {
            if (r != null && r.takesBows() && WeaponRule.isBow(held)) {
                return r;
            }
            for (WeaponRule x : this.module.rules.get()) {
                if ((x.kind != WeaponRule.Kind.GROUP || x.group != WeaponRule.Group.BOWS) && (x.kind != WeaponRule.Kind.ITEM || !"minecraft:bow".equals(x.item))) continue;
                return x;
            }
            return null;
        }
        if (r != null) {
            return r;
        }
        for (WeaponRule x : this.module.rules.get()) {
            if (x.kind != WeaponRule.Kind.GROUP || x.group != WeaponRule.Group.SWORDS) continue;
            return x;
        }
        return null;
    }

    String targetLabel(boolean bow) {
        WeaponRule r = this.targetRule(bow);
        WeaponRule.Group g = bow ? WeaponRule.Group.BOWS : WeaponRule.Group.SWORDS;
        return r == null ? g.displayName + " (new rule)" : r.targetLabel();
    }

    private boolean isBow(WheelSlotsSetting.Slot slot) {
        return slot != null && this.module.isBowWeapon(slot.weapon);
    }

    void remember(WeaponRule r) {
        if (r != null) {
            this.previous.put(r, new WheelSlotsSetting.Slot(r.weapon, r.finish, r.style));
        }
    }

    private boolean apply(WheelSlotsSetting.Slot slot) {
        if (slot == null || this.module.library.get(slot.weapon) == null) {
            return false;
        }
        boolean bow = this.isBow(slot);
        WeaponRule r = this.targetRule(bow);
        if (r == null) {
            r = WeaponRule.group(bow ? WeaponRule.Group.BOWS : WeaponRule.Group.SWORDS, "vanilla");
            this.module.rules.add(r);
        }
        if (slot.same(r.weapon, r.finish, r.style)) {
            return false;
        }
        this.remember(r);
        this.module.rules.setWeapon(r, slot.weapon);
        this.module.rules.setFinish(r, slot.finish);
        this.module.rules.setStyle(r, slot.style);
        if (!bow || WeaponRule.isBow(WeaponWheelContent.held())) {
            this.module.playDraw(this.module.library.get(slot.weapon));
        }
        return true;
    }

    void forgetForTest() {
        this.previous.clear();
    }

    @Override
    public int size() {
        return this.slots().size();
    }

    @Override
    public int perPage() {
        return 0;
    }

    @Override
    public int current() {
        int i;
        WeaponRule r = this.targetRule();
        String weapon = r == null ? "vanilla" : r.weapon;
        String finish = r == null ? null : r.finish;
        String style = r == null ? null : r.style;
        List<WheelSlotsSetting.Slot> list = this.slots();
        for (i = 0; i < list.size(); ++i) {
            if (!list.get(i).same(weapon, finish, style)) continue;
            return i;
        }
        for (i = 0; i < list.size(); ++i) {
            if (!list.get(i).same(weapon, finish)) continue;
            return i;
        }
        for (i = 0; i < list.size(); ++i) {
            if (!list.get((int)i).weapon.equals(weapon)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean apply(int index) {
        return index >= 0 && index < this.slots().size() && this.apply(this.slots().get(index));
    }

    @Override
    public boolean swapBack() {
        WheelSlotsSetting.Slot back;
        WeaponRule r = this.targetRule();
        WheelSlotsSetting.Slot slot = back = r == null ? null : this.previous.get(r);
        if (back == null || this.module.library.get(back.weapon) == null) {
            return false;
        }
        return this.apply(back);
    }

    private WeaponDef def(int index) {
        if (index < 0) {
            WeaponRule r = this.targetRule();
            return this.module.library.get(r == null ? "vanilla" : r.weapon);
        }
        return index < this.slots().size() ? this.module.library.get(this.slots().get((int)index).weapon) : null;
    }

    @Override
    public String name(int index) {
        WeaponDef d = this.def(index);
        return d == null ? (index < 0 ? "Missing weapon" : "Missing") : d.name;
    }

    @Override
    public String detail(int index) {
        WeaponOptions.StyleChoice style;
        WeaponOptions.Finish finish;
        WeaponDef d = this.def(index);
        if (d == null) {
            return "";
        }
        if (d.isVanilla()) {
            return "Your resource pack's item";
        }
        if (index < 0) {
            WeaponRule r = this.targetRule();
            finish = r == null ? null : WeaponOptions.Finish.of(r.finish);
            style = WeaponOptions.StyleChoice.of(r == null ? null : r.style);
        } else {
            finish = this.slots().get(index).finishOrNull();
            style = this.slots().get(index).styleChoice();
        }
        WeaponOptions.Finish f = finish != null ? finish : this.module.settingsOf((WeaponDef)d).finish.get();
        return d.categoryName() + " \u00b7 " + f.displayName + " \u00b7 " + (this.module.pixelOf(d, style) ? "Pixelated" : "HD");
    }

    @Override
    public String target() {
        List<WheelSlotsSetting.Slot> list = this.slots();
        return this.targetLabel(this.litIndex >= 0 && this.litIndex < list.size() && this.isBow(list.get(this.litIndex)));
    }

    @Override
    public boolean usable() {
        return this.module.isEnabled();
    }

    @Override
    public KeyBinding key() {
        return this.s.key.binding();
    }

    @Override
    public void pressed() {
        this.module.preloadWheel();
    }

    @Override
    public void lit(int index) {
        WeaponDef d;
        this.litIndex = index;
        if (index >= 0 && index < this.slots().size() && (d = this.module.library.get(this.slots().get((int)index).weapon)) != null && !d.isVanilla()) {
            WeaponAssets.of(d, WeaponAssets.Tier.FULL).request(this.module.textureSize());
        }
    }

    @Override
    public void idle() {
        if (this.icons != null) {
            this.icons.idle();
        }
    }

    @Override
    public void prepare(int[] shown, int count, int lit, int middle, int slotPx, int bigPx, boolean live, double time) {
        List<WheelSlotsSetting.Slot> slots = this.slots();
        float liveAngle = (float)(time * 24.0 % 360.0);
        int n = 0;
        for (int i = 0; i < count && n < this.requests.length; ++i) {
            int index = shown[i];
            if (index < 0 || index >= slots.size()) continue;
            WheelSlotsSetting.Slot slot = slots.get(index);
            WheelIcons.Request r = this.requests[n++];
            r.def = this.module.library.get(slot.weapon);
            r.finish = slot.finishOrNull();
            r.pixel = this.module.pixelOf(r.def, slot.styleChoice());
            r.lit = index == lit;
            r.angle = r.lit ? (float)(time * 90.0 % 360.0) : (liveAngle + (float)index * 47.0f) % 360.0f;
            r.cell = index % 32;
        }
        this.requestCount = n;
        WheelIcons.Request c = null;
        if (middle != -2) {
            WheelSlotsSetting.Slot sel;
            WheelSlotsSetting.Slot slot = sel = middle >= 0 && middle < slots.size() ? slots.get(middle) : null;
            if (sel == null) {
                WeaponRule r = this.targetRule();
                this.center.def = this.module.library.get(r == null ? "vanilla" : r.weapon);
                this.center.finish = r == null ? null : WeaponOptions.Finish.of(r.finish);
                this.center.pixel = this.module.pixelOf(this.center.def, WeaponOptions.StyleChoice.of(r == null ? null : r.style));
            } else {
                this.center.def = this.module.library.get(sel.weapon);
                this.center.finish = sel.finishOrNull();
                this.center.pixel = this.module.pixelOf(this.center.def, sel.styleChoice());
            }
            this.center.angle = (float)(time * 40.0 % 360.0);
            this.center.lit = true;
            c = this.center;
        }
        this.icons().prepare(this.requests, n, c, slotPx, bigPx, live);
    }

    @Override
    public boolean picture(int index, float x, float y, float size, float alpha) {
        WheelIcons ic = this.icons();
        int tex = ic.atlasTexture();
        int cell = index % 32;
        boolean ready = false;
        for (int i = 0; i < this.requestCount; ++i) {
            WheelIcons.Request r = this.requests[i];
            if (r.cell != cell || !r.ready || r.def == null) continue;
            ready = true;
            break;
        }
        if (tex <= 0 || !ready) {
            return false;
        }
        ic.cellUv(cell, this.uv);
        WeaponWheelContent.image(tex, x - size / 2.0f, y - size / 2.0f, size, size, this.uv[0], this.uv[1], this.uv[2], this.uv[3], alpha);
        return true;
    }

    @Override
    public boolean bigPicture(int index, float x, float y, float size, float alpha) {
        int tex = this.icons().bigTexture();
        if (tex <= 0 || !this.center.ready || this.center.def == null) {
            return false;
        }
        WeaponWheelContent.image(tex, x - size / 2.0f, y - size / 2.0f, size, size, 0.0f, 1.0f, 1.0f, 0.0f, alpha);
        return true;
    }

    private static void image(int tex, float x, float y, float w, float h, float u0, float v0, float u1, float v1, float a) {
        int c = Math.round(Math.max(0.0f, Math.min(1.0f, a)) * 255.0f);
        GlStateManager.func_179120_a((int)1, (int)771, (int)1, (int)771);
        Ui.image(tex, x, y, w, h, u0, v0, u1, v1, c << 24 | c << 16 | c << 8 | c);
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
    }
}


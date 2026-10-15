/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemAxe
 *  net.minecraft.item.ItemBow
 *  net.minecraft.item.ItemHoe
 *  net.minecraft.item.ItemPickaxe
 *  net.minecraft.item.ItemSpade
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public final class WeaponRule {
    static final String BOW_ITEM = "minecraft:bow";
    public static final String VANILLA = "vanilla";
    Kind kind;
    Group group = Group.SWORDS;
    String item;
    int damage = -1;
    String text = "";
    String weapon = "vanilla";
    String finish;
    String style;

    public boolean takesBows() {
        return this.kind == Kind.GROUP && this.group == Group.BOWS || this.kind == Kind.ITEM && BOW_ITEM.equals(this.item) || this.kind == Kind.NAME;
    }

    static boolean isBow(ItemStack stack) {
        return stack != null && stack.func_77973_b() instanceof ItemBow;
    }

    WeaponRule(Kind kind) {
        this.kind = kind;
    }

    static WeaponRule group(Group g, String weapon) {
        WeaponRule r = new WeaponRule(Kind.GROUP);
        r.group = g;
        r.weapon = weapon;
        return r;
    }

    static WeaponRule item(String item, int damage, String weapon) {
        WeaponRule r = new WeaponRule(Kind.ITEM);
        r.item = item;
        r.damage = damage;
        r.weapon = weapon;
        return r;
    }

    static WeaponRule name(String text, String weapon) {
        WeaponRule r = new WeaponRule(Kind.NAME);
        r.text = text;
        r.weapon = weapon;
        return r;
    }

    public Kind kind() {
        return this.kind;
    }

    public String weapon() {
        return this.weapon;
    }

    public String finish() {
        return this.finish;
    }

    public String style() {
        return this.style;
    }

    public boolean matches(ItemStack stack) {
        String t;
        if (stack == null || stack.func_77973_b() == null) {
            return false;
        }
        switch (this.kind) {
            case GROUP: {
                return this.group.contains(stack.func_77973_b());
            }
            case ITEM: {
                if (this.item == null || this.damage >= 0 && stack.func_77952_i() != this.damage) {
                    return false;
                }
                Object name = Item.field_150901_e.func_177774_c((Object)stack.func_77973_b());
                return name != null && name.toString().equals(this.item);
            }
        }
        String string = t = this.text == null ? "" : this.text.trim().toLowerCase(Locale.ROOT);
        if (t.isEmpty()) {
            return false;
        }
        String n = EnumChatFormatting.func_110646_a((String)stack.func_82833_r());
        return n != null && n.toLowerCase(Locale.ROOT).contains(t);
    }

    public String targetLabel() {
        switch (this.kind) {
            case GROUP: {
                return this.group.displayName;
            }
            case ITEM: {
                ItemStack s = this.stack();
                String n = s != null ? s.func_82833_r() : this.item;
                return this.damage >= 0 ? n + " (damage " + this.damage + ")" : n;
            }
        }
        return "Name contains \u201c" + this.text + "\u201d";
    }

    public ItemStack stack() {
        if (this.kind != Kind.ITEM || this.item == null) {
            return null;
        }
        Item i = (Item)Item.field_150901_e.func_82594_a((Object)new ResourceLocation(this.item));
        return i == null ? null : new ItemStack(i, 1, Math.max(0, this.damage));
    }

    JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("target", this.kind.name().toLowerCase(Locale.ROOT));
        switch (this.kind) {
            case GROUP: {
                o.addProperty("group", this.group.name().toLowerCase(Locale.ROOT));
                break;
            }
            case ITEM: {
                o.addProperty("item", this.item);
                o.addProperty("damage", (Number)this.damage);
                break;
            }
            default: {
                o.addProperty("text", this.text);
            }
        }
        o.addProperty("weapon", this.weapon);
        if (this.finish != null) {
            o.addProperty("finish", this.finish);
        }
        if (this.style != null) {
            o.addProperty("style", this.style);
        }
        return o;
    }

    static WeaponRule fromJson(JsonElement e) {
        WeaponRule r;
        if (e == null || !e.isJsonObject()) {
            return null;
        }
        JsonObject o = e.getAsJsonObject();
        String target = WeaponDef.str(o, "target", "group");
        if ("item".equalsIgnoreCase(target)) {
            r = new WeaponRule(Kind.ITEM);
            r.item = WeaponDef.str(o, "item", null);
            r.damage = (int)WeaponDef.num(o, "damage", -1.0);
            if (r.item == null) {
                return null;
            }
        } else if ("name".equalsIgnoreCase(target)) {
            r = new WeaponRule(Kind.NAME);
            r.text = WeaponDef.str(o, "text", "");
        } else {
            r = new WeaponRule(Kind.GROUP);
            String g = WeaponDef.str(o, "group", "swords");
            for (Group x : Group.values()) {
                if (!x.name().equalsIgnoreCase(g)) continue;
                r.group = x;
            }
        }
        r.weapon = WeaponDef.str(o, "weapon", VANILLA).toLowerCase(Locale.ROOT);
        r.finish = WeaponDef.str(o, "finish", null);
        r.style = WeaponOptions.StyleChoice.of(WeaponDef.str(o, "style", null)).json();
        return r;
    }

    WeaponRule copy() {
        return WeaponRule.fromJson((JsonElement)this.toJson());
    }

    public static enum Group {
        SWORDS("All swords"),
        AXES("All axes"),
        TOOLS("All pickaxes, shovels and hoes"),
        BOWS("All bows");

        public final String displayName;

        private Group(String displayName) {
            this.displayName = displayName;
        }

        boolean contains(Item item) {
            switch (this) {
                case SWORDS: {
                    return item instanceof ItemSword;
                }
                case AXES: {
                    return item instanceof ItemAxe;
                }
                case BOWS: {
                    return item instanceof ItemBow;
                }
            }
            return item instanceof ItemPickaxe || item instanceof ItemSpade || item instanceof ItemHoe;
        }
    }

    public static enum Kind {
        GROUP,
        ITEM,
        NAME;

    }
}


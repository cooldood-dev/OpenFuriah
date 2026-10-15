/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.settings.KeyBinding
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.module.weapons.Clip;
import com.furiah.visuals.module.weapons.ViewModels;
import com.furiah.visuals.module.weapons.WeaponDef;
import com.furiah.visuals.module.weapons.WeaponOptions;
import com.furiah.visuals.module.weapons.WeaponSettings;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;

final class Inspects {
    private final WeaponsModule module;
    private final Random random = new Random();
    private float autoTimer;
    private float autoTarget = -1.0f;
    private int order;
    private String last;
    private int lastHurt;
    private int lastSlot = -1;
    private boolean afterDraw;

    Inspects(WeaponsModule module) {
        this.module = module;
    }

    void tick(Minecraft mc) {
        EntityPlayerSP p = mc.field_71439_g;
        if (p == null) {
            return;
        }
        KeyBinding key = Keybinds.inspectWeapon;
        ViewModels.Hand hand = this.module.activeHand();
        int slot = p.field_71071_by.field_70461_c;
        if (this.lastSlot >= 0 && slot != this.lastSlot && hand != null) {
            this.cancel(hand);
        }
        this.lastSlot = slot;
        if (p.field_70737_aN > this.lastHurt && p.field_70737_aN > 0 && this.module.cancelOnDamage.get() && hand != null) {
            this.cancel(hand);
        }
        this.lastHurt = p.field_70737_aN;
        while (key != null && key.func_151468_f()) {
            if (hand == null) continue;
            if (hand.anim.inspecting()) {
                WeaponOptions.KeyAgain k = this.module.keyAgain.get();
                if (k == WeaponOptions.KeyAgain.CANCEL) {
                    this.cancel(hand);
                    continue;
                }
                this.start(hand, k == WeaponOptions.KeyAgain.NEXT);
                continue;
            }
            if (!Inspects.allowedByKey(p)) continue;
            this.start(hand, false);
        }
        WeaponOptions.AutoInspect auto = this.module.autoInspect.get();
        if (auto == WeaponOptions.AutoInspect.OFF || hand == null) {
            this.autoTimer = 0.0f;
            this.autoTarget = -1.0f;
        } else if (hand.anim.inspecting() || hand.anim.drawing()) {
            this.autoTimer = 0.0f;
        } else if (this.idle(mc, p)) {
            if (this.autoTarget < 0.0f) {
                this.autoTarget = this.nextWait(auto);
            }
            this.autoTimer += 0.05f;
            if (this.autoTimer >= this.autoTarget) {
                this.start(hand, false);
                this.autoTimer = 0.0f;
                this.autoTarget = this.nextWait(auto);
            }
        }
        if (this.afterDraw && hand != null && !hand.anim.drawing()) {
            this.afterDraw = false;
            if (Inspects.allowedByKey(p)) {
                this.start(hand, false);
            }
        }
    }

    private float nextWait(WeaponOptions.AutoInspect auto) {
        if (auto == WeaponOptions.AutoInspect.EVERY) {
            return this.module.autoEvery.getFloat();
        }
        float lo = Math.min(this.module.autoMin.getFloat(), this.module.autoMax.getFloat());
        float hi = Math.max(this.module.autoMin.getFloat(), this.module.autoMax.getFloat());
        return lo + this.random.nextFloat() * (hi - lo);
    }

    private static boolean allowedByKey(EntityPlayerSP p) {
        return !p.func_71039_bw() && !p.func_70632_aY();
    }

    private boolean idle(Minecraft mc, EntityPlayerSP p) {
        if (mc.field_71462_r != null || p.func_71039_bw() || p.func_70632_aY() || Combat.fighting() || p.field_82175_bq) {
            return false;
        }
        if (this.module.autoNotSprinting.get() && p.func_70051_ag()) {
            return false;
        }
        return !this.module.autoFirstPersonOnly.get() || mc.field_71474_y.field_74320_O == 0;
    }

    void drawn(ViewModels.Hand hand) {
        if (this.module.afterEquip.get() && this.random.nextFloat() * 100.0f < this.module.afterEquipChance.getFloat()) {
            this.afterDraw = true;
        }
    }

    void cancel(ViewModels.Hand hand) {
        ViewModels.Hand other;
        if (hand != null) {
            hand.anim.cancelInspect();
        }
        if ((other = this.module.dualLeftHand()) != null && other != hand) {
            other.anim.cancelInspect();
        }
    }

    boolean start(ViewModels.Hand hand, boolean next) {
        WeaponDef def = hand.def;
        WeaponSettings s = hand.settings;
        if (def == null || s == null) {
            return false;
        }
        List<String> enabled = s.inspects.enabled();
        if (enabled.isEmpty()) {
            return false;
        }
        WeaponOptions.InspectOrder o = s.inspectOrder.get();
        String id = o == WeaponOptions.InspectOrder.ALWAYS_SAME ? enabled.get(0) : (o == WeaponOptions.InspectOrder.IN_ORDER ? enabled.get(this.order++ % enabled.size()) : this.weighted(s, enabled, next || enabled.size() > 1 ? this.last : null));
        if (!this.play(hand, id)) {
            return false;
        }
        this.last = id;
        return true;
    }

    boolean play(ViewModels.Hand hand, String id) {
        Clip c;
        Clip clip = this.clipFor(hand.def, id);
        if (clip == null) {
            return false;
        }
        hand.anim.startInspect(clip, this.module.inspectSpeed.getFloat());
        ViewModels.Hand other = this.module.dualLeftHand();
        if (other != null && other != hand && other.def != null && (c = this.clipFor(other.def, id)) != null) {
            other.anim.startInspect(c, this.module.inspectSpeed.getFloat());
        }
        return true;
    }

    private String weighted(WeaponSettings s, List<String> enabled, String not) {
        int total = 0;
        for (String e : enabled) {
            if (e.equals(not)) continue;
            total += s.inspects.weight(e);
        }
        if (total <= 0) {
            return enabled.get(0);
        }
        int r = this.random.nextInt(total);
        for (String e : enabled) {
            if (e.equals(not) || (r -= s.inspects.weight(e)) >= 0) continue;
            return e;
        }
        return enabled.get(0);
    }

    static String displayName(String id) {
        String[] pairs = new String[]{"flip_present", "Flip & Present", "toss_catch", "Toss & Catch", "pull_start", "Pull-Start", "retract_reignite", "Retract & Re-ignite"};
        for (int i = 0; i < pairs.length; i += 2) {
            if (!pairs[i].equals(id)) continue;
            return pairs[i + 1];
        }
        StringBuilder sb = new StringBuilder();
        for (String word : id.split("_")) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    Clip clipFor(WeaponDef def, String inspect) {
        return this.module.clips.find(inspect, def.id, def.animations, "inspect");
    }

    boolean playClip(ViewModels.Hand hand, String name) {
        Clip c = this.module.clips.get(name);
        if (c == null || hand == null) {
            return false;
        }
        hand.anim.startInspect(c, this.module.inspectSpeed.getFloat());
        return true;
    }
}


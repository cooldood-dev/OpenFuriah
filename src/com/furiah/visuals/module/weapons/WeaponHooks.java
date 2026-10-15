/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelPlayer
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.client.renderer.entity.layers.LayerHeldItem
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.module.weapons;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.ui.UiHooks;
import com.furiah.visuals.module.weapons.ThirdPerson;
import com.furiah.visuals.module.weapons.WeaponWheel;
import com.furiah.visuals.module.weapons.WeaponsModule;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class WeaponHooks {
    static final String FIRST_PERSON = "firstPerson";
    static final String FIRST_PERSON_END = "firstPersonEnd";
    private static WeaponsModule module;
    private static boolean broken;
    private static String brokenReason;
    private static Boolean hooksIn;
    private static Entity worldEntity;
    private static float worldPartialTicks;
    private static boolean wheelBroken;
    private static Set<String> installed;
    private static boolean pluginLoaded;
    private static boolean looked;

    private WeaponHooks() {
    }

    private static WeaponsModule module() {
        Module m;
        if (module == null && (m = FuriahsVisuals.instance.getModules().get("weapons")) instanceof WeaponsModule) {
            module = (WeaponsModule)m;
        }
        return module;
    }

    private static boolean active() {
        WeaponsModule m = WeaponHooks.module();
        return m != null && m.isEnabled() && !broken && WeaponHooks.hooksIn();
    }

    static boolean hooksIn() {
        if (hooksIn == null) {
            hooksIn = WeaponHooks.missingHooks().isEmpty();
        }
        return hooksIn;
    }

    static List<String> missingHooks() {
        ArrayList<String> missing = new ArrayList<String>();
        for (String h : new String[]{FIRST_PERSON, FIRST_PERSON_END, "armPose", "heldItem", "heldItemEnd", "icon"}) {
            if (WeaponHooks.installed(h)) continue;
            missing.add(h);
        }
        return missing;
    }

    static boolean broken() {
        return broken;
    }

    static String brokenReason() {
        return brokenReason;
    }

    private static void fail(String where, Throwable e) {
        if (!broken) {
            broken = true;
            brokenReason = "Weapons stopped after an error (" + e + ") and items are drawn as vanilla until you restart.";
            FuriahsVisuals.LOG.error("Weapons: {} failed; the section is off for this session", new Object[]{where, e});
        }
    }

    public static boolean firstPerson(ItemStack itemToRender, float partialTicks) {
        if (!WeaponHooks.active()) {
            return false;
        }
        try {
            return module.firstPerson(itemToRender, partialTicks);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the first-person view model", e);
            return false;
        }
    }

    public static void firstPersonEnd(float partialTicks) {
        if (module == null || broken) {
            return;
        }
        try {
            module.firstPersonEnd(partialTicks);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the first-person view model", e);
        }
    }

    public static void maskPass(boolean on) {
        WeaponsModule.maskPass = on;
    }

    public static boolean icon(ItemStack stack, int x, int y, float zLevel) {
        if (stack == null || !WeaponHooks.active()) {
            return false;
        }
        try {
            return module.icon(stack, x, y, zLevel);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the weapon icons", e);
            return false;
        }
    }

    public static void armPose(ModelPlayer model, Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks) {
        if (entity instanceof AbstractClientPlayer) {
            ThirdPerson.resetShoulders((ModelBiped)model, "slim".equals(((AbstractClientPlayer)entity).func_175154_l()));
        }
        if (!WeaponHooks.active()) {
            return;
        }
        try {
            module.thirdPerson().pose((ModelBiped)model, entity, limbSwing, limbSwingAmount, ageInTicks);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the third-person pose", e);
        }
    }

    public static void worldItemEntity(Entity entity, float partialTicks) {
        worldEntity = entity;
        worldPartialTicks = partialTicks;
    }

    public static boolean worldItem(ItemStack stack, boolean frame) {
        if (stack == null || worldEntity == null || !WeaponHooks.active()) {
            return false;
        }
        try {
            return module.thirdPerson().drawWorldItem(worldEntity, stack, frame, worldPartialTicks);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("dropped items and item frames", e);
            return false;
        }
    }

    public static void armorPose(ModelBiped model, Entity entity) {
        if (!(entity instanceof EntityPlayer) || !WeaponHooks.active()) {
            return;
        }
        try {
            module.thirdPerson().copyPose(model, entity);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the third-person pose", e);
        }
    }

    public static boolean heldItem(ModelBase model, EntityLivingBase entity, float partialTicks) {
        if (!WeaponHooks.active() || !(model instanceof ModelBiped)) {
            return false;
        }
        try {
            return module.thirdPerson().drawHeld((ModelBiped)model, entity, partialTicks);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the third-person weapon", e);
            return false;
        }
    }

    public static void heldItemEnd(ModelBase model, EntityLivingBase entity) {
        if (!WeaponHooks.active() || !(model instanceof ModelBiped)) {
            return;
        }
        try {
            module.thirdPerson().drawVanillaCopy((ModelBiped)model, entity);
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.fail("the third-person left hand", e);
        }
    }

    private static void wheelFail(String where, Throwable e) {
        if (!wheelBroken) {
            wheelBroken = true;
            FuriahsVisuals.LOG.error("Weapons: the wheels failed ({}) and are off for this session", new Object[]{where, e});
        }
        try {
            for (WeaponWheel w : WeaponWheel.ALL) {
                w.cancel(false);
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void wheelFrame() {
        WeaponHooks.module();
        if (wheelBroken) {
            return;
        }
        try {
            for (WeaponWheel w : WeaponWheel.ALL) {
                w.frame();
                if (!w.showing()) continue;
                w.renderer.prepare();
            }
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.wheelFail("its frame", e);
        }
    }

    public static boolean turn(Object entity, float yaw, float pitch) {
        if (wheelBroken || entity != Minecraft.func_71410_x().field_71439_g) {
            return false;
        }
        try {
            for (WeaponWheel w : WeaponWheel.ALL) {
                if (!w.turn(yaw, pitch)) continue;
                return true;
            }
            return false;
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.wheelFail("the mouse", e);
            return false;
        }
    }

    public static boolean wheelMouse(int button, boolean down, int wheelTurn) {
        if (wheelBroken) {
            return false;
        }
        try {
            for (WeaponWheel w : WeaponWheel.ALL) {
                if (!w.mouse(button, down, wheelTurn)) continue;
                return true;
            }
            return false;
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.wheelFail("the mouse", e);
            return false;
        }
    }

    public static void wheelKeyInput() {
        if (wheelBroken) {
            return;
        }
        try {
            for (WeaponWheel w : WeaponWheel.ALL) {
                w.keyInput();
            }
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.wheelFail("the keys", e);
        }
    }

    public static boolean wheelScreen(GuiScreen screen) {
        if (wheelBroken) {
            return false;
        }
        try {
            boolean keep = false;
            for (WeaponWheel w : WeaponWheel.ALL) {
                keep |= w.screenOpening(screen);
            }
            return keep;
        }
        catch (LinkageError | RuntimeException e) {
            WeaponHooks.wheelFail("a screen opening", e);
            return false;
        }
    }

    static boolean turnHooked() {
        return UiHooks.installed("turn", Entity.class);
    }

    public static String hookCheckForTest() {
        WeaponHooks.installed(FIRST_PERSON);
        boolean reported = pluginLoaded && installed != null;
        StringBuilder sb = new StringBuilder(reported ? "plugin reported" : "PLUGIN DID NOT REPORT");
        for (String h : new String[]{FIRST_PERSON, FIRST_PERSON_END, "armPose", "heldItem", "heldItemEnd", "icon"}) {
            sb.append("; ").append(h).append(" plugin").append(reported ? (installed.contains(h) ? "+" : "-") : "?").append(" class").append(WeaponHooks.merged(h) ? "+" : "-");
        }
        return sb.toString();
    }

    static boolean installed(String hook) {
        if (!looked) {
            looked = true;
            try {
                Set set;
                Class<?> plugin = Class.forName("com.furiah.visuals.mixin.FuriahMixinPlugin", false, WeaponHooks.class.getClassLoader());
                Field loaded = plugin.getField("loaded");
                Field hooks = plugin.getField("INSTALLED");
                pluginLoaded = loaded.getBoolean(null);
                installed = set = (Set)hooks.get(null);
            }
            catch (Throwable e) {
                pluginLoaded = false;
                installed = null;
            }
            if (!pluginLoaded) {
                FuriahsVisuals.LOG.info("Weapons: the mixin plugin did not report; the hooks are looked up in their classes instead");
            }
        }
        if (pluginLoaded && installed != null) {
            return installed.contains(hook);
        }
        return WeaponHooks.merged(hook);
    }

    private static boolean merged(String hook) {
        Class<ItemRenderer> target;
        if (FIRST_PERSON.equals(hook) || FIRST_PERSON_END.equals(hook)) {
            target = ItemRenderer.class;
        } else if ("armPose".equals(hook)) {
            target = ModelPlayer.class;
        } else if ("heldItem".equals(hook) || "heldItemEnd".equals(hook)) {
            target = LayerHeldItem.class;
        } else if ("icon".equals(hook)) {
            target = RenderItem.class;
        } else {
            return false;
        }
        try {
            for (Method m : target.getDeclaredMethods()) {
                String name = m.getName();
                int at = name.indexOf("fv$" + hook);
                int end = at + 3 + hook.length();
                if (at < 0 || name.length() != end && name.charAt(end) != '$') continue;
                return true;
            }
        }
        catch (Throwable e) {
            FuriahsVisuals.LOG.warn("Weapons: could not look for the {} hook in {}", new Object[]{hook, target.getName(), e});
        }
        return false;
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.mixin;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.lib.tree.AbstractInsnNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.MethodInsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public abstract class FuriahMixinPluginBase
implements IMixinConfigPlugin {
    public static final Set<String> INSTALLED = Collections.synchronizedSet(new HashSet());
    public static volatile boolean loaded;
    private static final Map<String, String[]> HOOKS;

    @Override
    public void onLoad(String mixinPackage) {
        loaded = true;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        try {
            List<MethodNode> methods;
            String[] hooks = FuriahMixinPluginBase.hooksOf(mixinClassName);
            if (hooks == null) {
                return;
            }
            try {
                methods = targetClass == null ? null : targetClass.methods;
            }
            catch (NoSuchFieldError e) {
                methods = null;
            }
            if (methods == null || methods.isEmpty()) {
                FuriahMixinPluginBase.trust(hooks);
                return;
            }
            for (MethodNode method : methods) {
                if (method.instructions == null) continue;
                for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                    if (!(insn instanceof MethodInsnNode)) continue;
                    FuriahMixinPluginBase.note(hooks, ((MethodInsnNode)insn).name);
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static String[] hooksOf(String mixinClassName) {
        return HOOKS.get(mixinClassName.substring(mixinClassName.lastIndexOf(46) + 1));
    }

    static void trust(String[] hooks) {
        Collections.addAll(INSTALLED, hooks);
    }

    static void note(String[] hooks, String name) {
        int at = name.indexOf("fv$");
        if (at < 0) {
            return;
        }
        for (String hook : hooks) {
            int end = at + 3 + hook.length();
            if (!name.startsWith(hook, at + 3) || name.length() != end && name.charAt(end) != '$') continue;
            INSTALLED.add(hook);
        }
    }

    static {
        HOOKS = new HashMap<String, String[]>();
        HOOKS.put("MixinEffectRenderer", new String[]{"spawnHead", "spawnTail", "emitHead", "drawParticle", "drawStart", "drawEnd"});
        HOOKS.put("MixinEntityParticleEmitter", new String[]{"emitterSpawn"});
        HOOKS.put("MixinRenderGlobal", new String[]{"bypassSetting", "skyLast"});
        HOOKS.put("MixinWorld", new String[]{"skyColor", "cloudColor", "celestialAngle", "rainStrength", "thunderStrength"});
        HOOKS.put("MixinEntityPlayerSP", new String[]{"critPrediction", "sharpPrediction"});
        HOOKS.put("MixinNetHandlerPlayClient", new String[]{"critPacket"});
        HOOKS.put("MixinEntityLivingBase", new String[]{"poof"});
        HOOKS.put("MixinRender", new String[]{"hideShadow", "nametag"});
        HOOKS.put("MixinRendererLivingEntity", new String[]{"nametagSneak", "nametagOwn"});
        HOOKS.put("MixinGuiIngameForge", new String[]{"itemName", "actionBar"});
        HOOKS.put("MixinItemRenderer", new String[]{"firstPerson", "firstPersonEnd"});
        HOOKS.put("MixinModelPlayer", new String[]{"armPose"});
        HOOKS.put("MixinModelBiped", new String[]{"armorPose"});
        HOOKS.put("MixinRenderEntityItem", new String[]{"droppedStart", "droppedItem"});
        HOOKS.put("MixinRenderItemFrame", new String[]{"frameStart", "frameItem"});
        HOOKS.put("MixinLayerHeldItem", new String[]{"heldItem", "heldItemEnd"});
        HOOKS.put("MixinRenderItem", new String[]{"icon", "iconPlain"});
        HOOKS.put("MixinGuiIngame", new String[]{"scoreboard"});
        HOOKS.put("MixinGuiNewChat", new String[]{"chatDraw", "chatHit", "chatScroll", "chatResetScroll", "chatLineStart", "chatLineEnd"});
        HOOKS.put("MixinGuiChat", new String[]{"chatInit", "chatInput", "chatInputBg", "chatTextBefore", "chatTextAfter"});
        HOOKS.put("MixinLayerArmorBase", new String[]{"hideArmor"});
        HOOKS.put("MixinLayerCustomHead", new String[]{"hideHead"});
        HOOKS.put("MixinEntityRenderer", new String[]{"hurtShake", "beforeHand", "beforeHud", "afterHud", "lightmapStart", "gamma", "lightmapEnd", "snowFall", "snowSplash"});
        HOOKS.put("MixinEntity", new String[]{"turn"});
        HOOKS.put("MixinNetworkPlayerInfo", new String[]{"skinInfo", "modelInfo"});
        HOOKS.put("MixinAbstractClientPlayer", new String[]{"skinPlayer", "modelPlayer"});
        HOOKS.put("MixinSoundManager", new String[]{"soundUrl"});
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.AbstractInsnNode
 *  org.objectweb.asm.tree.ClassNode
 *  org.objectweb.asm.tree.MethodInsnNode
 *  org.objectweb.asm.tree.MethodNode
 */
package com.furiah.visuals.mixin;

import com.furiah.visuals.mixin.FuriahMixinPluginBase;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class FuriahMixinPlugin
extends FuriahMixinPluginBase {
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        try {
            String[] hooks = FuriahMixinPlugin.hooksOf(mixinClassName);
            if (hooks == null) {
                return;
            }
            if (targetClass == null || targetClass.methods == null || targetClass.methods.isEmpty()) {
                FuriahMixinPlugin.trust(hooks);
                return;
            }
            for (MethodNode method : targetClass.methods) {
                if (method.instructions == null) continue;
                for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                    if (!(insn instanceof MethodInsnNode)) continue;
                    FuriahMixinPlugin.note(hooks, ((MethodInsnNode)insn).name);
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}


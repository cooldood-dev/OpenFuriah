/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.command.CommandBase
 *  net.minecraft.command.ICommandSender
 *  net.minecraft.util.BlockPos
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.GuiCheck;
import com.furiah.visuals.gui.GuiColors;
import com.furiah.visuals.gui.UiProbe;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.watermark.IslandCheck;
import com.furiah.visuals.module.weapons.WeaponsModule;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.web.WebsiteExport;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;

final class FuriahCommand
extends CommandBase {
    FuriahCommand() {
    }

    public String func_71517_b() {
        return "furiah";
    }

    public String func_71518_a(ICommandSender sender) {
        return "/furiah [movehud | dummy [remove|jump|run|kill [crit]] | weapon [reload|play <clip>] | gui [check|overlay|colors] | export website]";
    }

    public List<String> func_71514_a() {
        return Collections.singletonList("furiahsvisuals");
    }

    public boolean func_71519_b(ICommandSender sender) {
        return true;
    }

    public int func_82362_a() {
        return 0;
    }

    public void func_71515_b(ICommandSender sender, String[] args) {
        String action;
        Minecraft mc = Minecraft.func_71410_x();
        if (args.length == 0) {
            FuriahsVisuals.instance.openMenuNextTick();
            return;
        }
        if ("movehud".equalsIgnoreCase(args[0]) || "hud".equalsIgnoreCase(args[0])) {
            if (mc.field_71441_e != null) {
                FuriahsVisuals.instance.openMoveHudNextTick();
            }
            return;
        }
        if ("gui".equalsIgnoreCase(args[0])) {
            String what;
            String string = what = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";
            if (what.equals("check") && args.length > 2 && args[2].equalsIgnoreCase("island")) {
                if (!IslandCheck.start("the menu was not checked", 0)) {
                    FuriahsVisuals.chat("The island's check needs a world and the WaterMark on.");
                }
            } else if (what.equals("check")) {
                GuiCheck.request();
            } else if (what.equals("overlay")) {
                UiProbe.overlay = !UiProbe.overlay;
                FuriahsVisuals.chat(UiProbe.overlay ? "GUI overlay on: the menu outlines every control and text, overlapping ones in red." : "GUI overlay off.");
            } else if (what.equals("colors") || what.equals("colours")) {
                GuiColors.request();
            } else {
                FuriahsVisuals.chat("Usage: /furiah gui check [island] | overlay | colors");
            }
            return;
        }
        if ("export".equalsIgnoreCase(args[0])) {
            if (args.length > 1 && "website".equalsIgnoreCase(args[1])) {
                WebsiteExport.fromCommand();
            } else {
                FuriahsVisuals.chat("Usage: /furiah export website");
            }
            return;
        }
        if ("weapon".equalsIgnoreCase(args[0]) || "weapons".equalsIgnoreCase(args[0])) {
            Module m = FuriahsVisuals.instance.getModules().get("weapons");
            if (m instanceof WeaponsModule) {
                FuriahsVisuals.chat(((WeaponsModule)m).command(Arrays.copyOfRange(args, 1, args.length)));
            }
            return;
        }
        if (!"dummy".equalsIgnoreCase(args[0])) {
            FuriahsVisuals.chat("Usage: " + this.func_71518_a(sender));
            return;
        }
        String string = action = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";
        if (action.isEmpty() || action.equals("spawn")) {
            TestDummy.spawn(mc);
        } else if (action.equals("remove")) {
            TestDummy.remove(mc, true);
        } else if (action.equals("run")) {
            if (TestDummy.runAround(mc, Long.MAX_VALUE, true)) {
                FuriahsVisuals.chat("The test dummy runs circles around you (sprinting, jumping now and then) to try Trails with All players, team colors, Fair play and Calm in combat; \u00a7f/furiah dummy remove\u00a77 stops it.");
            }
        } else if (action.equals("kill")) {
            boolean crit;
            boolean bl = crit = args.length > 2 && "crit".equalsIgnoreCase(args[2]);
            if (!mc.func_71356_B()) {
                FuriahsVisuals.chat("The test dummy only works in singleplayer (the menu's Test kill plays on a copy of you).");
            } else if (TestDummy.isDead()) {
                FuriahsVisuals.chat("The test dummy is already dead; it comes back in a moment.");
            } else if (!FuriahsVisuals.instance.getKillEffects().isEnabled()) {
                FuriahsVisuals.chat("Kill Effects is switched off.");
            } else {
                FuriahsVisuals.instance.getKillEffects().testKill(mc, crit);
            }
        } else if (action.equals("jump")) {
            boolean on;
            BooleanSetting jumps = FuriahCommand.dummyJumpSetting();
            boolean bl = on = !TestDummy.isJumping();
            if (jumps != null) {
                jumps.set(on);
            } else {
                TestDummy.setJumping(on);
            }
            FuriahsVisuals.chat(on ? "The test dummy now jumps every 2 seconds." : "The test dummy stopped jumping.");
        } else {
            FuriahsVisuals.chat("Usage: " + this.func_71518_a(sender));
        }
    }

    private static BooleanSetting dummyJumpSetting() {
        Module m = FuriahsVisuals.instance.getModules().get("landing_impact");
        if (m == null) {
            return null;
        }
        for (Setting s : m.getSettings()) {
            if (!(s instanceof BooleanSetting) || !s.getId().equals("dummyJumps")) continue;
            return (BooleanSetting)s;
        }
        return null;
    }

    public List<String> func_180525_a(ICommandSender sender, String[] args, BlockPos pos) {
        Module m;
        if (args.length == 1) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"movehud", "dummy", "weapon", "gui", "export"});
        }
        if (args.length == 2 && "export".equalsIgnoreCase(args[0])) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"website"});
        }
        if (args.length == 2 && "gui".equalsIgnoreCase(args[0])) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"check", "overlay", "colors"});
        }
        if (args.length == 2 && "weapon".equalsIgnoreCase(args[0])) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"reload", "play", "check"});
        }
        if (args.length == 3 && "weapon".equalsIgnoreCase(args[0]) && "play".equalsIgnoreCase(args[1]) && (m = FuriahsVisuals.instance.getModules().get("weapons")) instanceof WeaponsModule) {
            return FuriahCommand.func_71530_a((String[])args, (String[])((WeaponsModule)m).clipNames().toArray(new String[0]));
        }
        if (args.length == 2 && "dummy".equalsIgnoreCase(args[0])) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"remove", "jump", "kill", "run"});
        }
        if (args.length == 3 && "dummy".equalsIgnoreCase(args[0]) && "kill".equalsIgnoreCase(args[1])) {
            return FuriahCommand.func_71530_a((String[])args, (String[])new String[]{"crit"});
        }
        return null;
    }
}


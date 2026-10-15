/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 *  org.lwjgl.opengl.Display
 *  org.lwjgl.opengl.DisplayMode
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.module.ui.MoveHudScreen;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

final class UiMoveHudTest {
    private static int savedGuiScale = -1;
    private static int[] savedWindow;

    private UiMoveHudTest() {
    }

    static boolean handles(String action) {
        return action.startsWith("mh") || action.startsWith("guiscale:") || action.startsWith("winsize:");
    }

    private static MoveHudScreen editor(Minecraft mc) {
        if (!(mc.field_71462_r instanceof MoveHudScreen)) {
            throw new IllegalStateException("Move HUD's editor isn't open (" + mc.field_71462_r + ")");
        }
        return (MoveHudScreen)mc.field_71462_r;
    }

    static void run(Minecraft mc, UiModule u, String action) {
        if (action.equals("mhopen") || action.equals("mhfrommenu")) {
            u.openMoveHud();
            boolean open = mc.field_71462_r instanceof MoveHudScreen;
            if (open) {
                ((MoveHudScreen)mc.field_71462_r).parkForTest();
            }
            SelfTest.report("move hud: opened " + (open ? "(OK)" : "(FAIL: " + mc.field_71462_r + ")"));
        } else if (action.startsWith("mhpress:")) {
            String[] p = action.substring(8).split(":");
            String[] f = p[1].split(",");
            SelfTest.report("move hud: " + UiMoveHudTest.editor(mc).pressForTest(p[0], Float.parseFloat(f[0]), Float.parseFloat(f[1])));
        } else if (action.startsWith("mhmoveto:") || action.startsWith("mhmovefree:")) {
            boolean free = action.startsWith("mhmovefree:");
            String[] v = action.substring(free ? 11 : 9).split(",");
            UiMoveHudTest.editor(mc).moveToForTest(v[0], v[1], free);
        } else if (action.equals("mhrelease")) {
            UiMoveHudTest.editor(mc).releaseForTest();
        } else if (action.startsWith("mhscroll:")) {
            String[] p = action.substring(9).split(":");
            UiMoveHudTest.editor(mc).scrollForTest(p[0], Integer.parseInt(p[1]));
        } else if (action.startsWith("mhresize:")) {
            String[] p = action.substring(9).split(":");
            String[] d = p[2].split(",");
            SelfTest.report("move hud: " + UiMoveHudTest.editor(mc).resizeForTest(p[0], p[1], Float.parseFloat(d[0]), Float.parseFloat(d[1])));
        } else if (action.startsWith("mhreset:")) {
            UiMoveHudTest.editor(mc).resetForTest(action.substring(8));
        } else if (action.equals("mhstate")) {
            SelfTest.report("move hud: " + UiMoveHudTest.editor(mc).stateForTest());
        } else if (action.equals("mhpos")) {
            SelfTest.report("move hud places: " + UiMoveHudTest.places(u));
        } else if (action.equals("mhdone")) {
            UiMoveHudTest.editor(mc).doneForTest();
            SelfTest.report("move hud: done, now showing " + (mc.field_71462_r == null ? "the game" : mc.field_71462_r.getClass().getSimpleName()));
        } else if (action.equals("mhresetall")) {
            u.scoreboard().resetPlace();
            u.chat().resetPlace();
            u.itemHud().resetPlace();
            u.itemHud().resetBarsPlace();
            FuriahsVisuals.instance.getWaterMark().resetIslandPlace();
        } else if (action.equals("mhsaved")) {
            SelfTest.report("move hud saved: " + UiMoveHudTest.saved());
        } else if (action.equals("mhactionbar")) {
            mc.field_71456_v.func_175188_a((IChatComponent)new ChatComponentText("\u00a7aAction bar: \u00a7fstays above the hotbar"), false);
        } else if (action.startsWith("winsize:")) {
            String spec = action.substring(8);
            if (spec.equals("restore")) {
                if (savedWindow == null) {
                    return;
                }
                spec = savedWindow[0] + "x" + savedWindow[1];
                savedWindow = null;
            } else if (savedWindow == null) {
                savedWindow = new int[]{mc.field_71443_c, mc.field_71440_d};
            }
            String[] v = spec.split("x");
            int w = Integer.parseInt(v[0]);
            int h = Integer.parseInt(v[1]);
            try {
                Display.setDisplayMode((DisplayMode)new DisplayMode(w, h));
                Method resize = ReflectionHelper.findMethod(Minecraft.class, (Object)mc, (String[])new String[]{"resize", "func_71370_a"}, (Class[])new Class[]{Integer.TYPE, Integer.TYPE});
                resize.invoke(mc, w, h);
                SelfTest.report("window now " + mc.field_71443_c + " x " + mc.field_71440_d);
            }
            catch (Exception e) {
                SelfTest.report("could not resize the window: " + e);
            }
        } else if (action.startsWith("guiscale:")) {
            String v = action.substring(9);
            if (v.equals("restore")) {
                if (savedGuiScale >= 0) {
                    mc.field_71474_y.field_74335_Z = savedGuiScale;
                    savedGuiScale = -1;
                }
            } else {
                if (savedGuiScale < 0) {
                    savedGuiScale = mc.field_71474_y.field_74335_Z;
                }
                mc.field_71474_y.field_74335_Z = Integer.parseInt(v);
            }
        } else {
            throw new IllegalArgumentException("unknown Move HUD self-test action " + action);
        }
    }

    private static String places(UiModule u) {
        WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
        return "scoreboard " + u.scoreboard().positionSetting().describe() + " at " + u.scoreboard().scaleSetting().format() + "; chat " + u.chat().positionSetting().describe() + " at " + u.chat().scaleSetting().format() + ", " + u.chat().sizeLabel() + "; item hud " + u.itemHud().positionSetting().describe() + " at " + u.itemHud().scaleSetting().format() + ", " + String.format(Locale.ROOT, "%.1f", Float.valueOf(u.itemHud().extraHeight())) + " higher than vanilla; hearts & hunger " + u.itemHud().barsPositionSetting().describe() + " at " + u.itemHud().barsScaleSetting().format() + "; island " + wm.islandAnchor() + " at " + wm.islandScale().format();
    }

    private static String saved() {
        try {
            String json = new String(Files.readAllBytes(FuriahsVisuals.instance.getConfig().getFile().toPath()), StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            for (String id : new String[]{"scoreboard.position", "chat.position", "itemhud.position", "itemhud.barsPosition", "chat.scale", "chat.width", "chat.heightOpen", "itemhud.scale", "itemhud.barsScale"}) {
                int end;
                int i;
                int at = json.indexOf("\"" + id + "\"");
                if (at < 0) {
                    sb.append(id).append(" missing; ");
                    continue;
                }
                for (i = json.indexOf(58, at) + 1; i < json.length() && Character.isWhitespace(json.charAt(i)); ++i) {
                }
                if (i < json.length() && json.charAt(i) == '{') {
                    end = json.indexOf(125, i) + 1;
                } else {
                    for (end = i; end < json.length() && ",}\r\n".indexOf(json.charAt(end)) < 0; ++end) {
                    }
                }
                sb.append(json.substring(at, Math.max(at, end)).replaceAll("\\s+", " ")).append("; ");
            }
            return sb.toString().trim();
        }
        catch (Exception e) {
            return "could not read the config: " + e;
        }
    }
}


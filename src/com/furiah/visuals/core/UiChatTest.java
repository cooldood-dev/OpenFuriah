/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiNewChat
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.GuiSleepMP
 *  net.minecraft.client.gui.GuiTextField
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.event.ClickEvent
 *  net.minecraft.event.ClickEvent$Action
 *  net.minecraft.event.HoverEvent
 *  net.minecraft.event.HoverEvent$Action
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.ChatStyle
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.IChatComponent
 *  net.minecraftforge.fml.relauncher.ReflectionHelper
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.module.ui.chat.ChatElement;
import java.lang.reflect.Method;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

final class UiChatTest {
    static final String LINK = "https://example.com/fv-test";
    static final String COMMAND = "/fvtest";
    private static float savedWidth = -1.0f;
    private static float savedOpacity;
    private static float savedScale;

    private UiChatTest() {
    }

    private static GuiNewChat chat() {
        return Minecraft.func_71410_x().field_71456_v.func_146158_b();
    }

    static void say(String text) {
        UiChatTest.chat().func_146227_a((IChatComponent)new ChatComponentText(text));
    }

    static void setup() {
        ChatComponentText welcome = new ChatComponentText("\u00a77[\u00a7bServer\u00a77] \u00a7fWelcome! Type ");
        ChatComponentText cmd = new ChatComponentText(COMMAND);
        cmd.func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.YELLOW).func_150241_a(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, COMMAND)).func_150209_a(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (IChatComponent)new ChatComponentText("Click to type /fvtest"))));
        welcome.func_150257_a((IChatComponent)cmd);
        welcome.func_150257_a((IChatComponent)new ChatComponentText("\u00a7f for help."));
        UiChatTest.chat().func_146227_a((IChatComponent)welcome);
        UiChatTest.say("<\u00a7aMossyMoth\u00a7r> anyone up for a duel?");
        ChatComponentText event = new ChatComponentText("\u00a7d\u00a7lEVENT \u00a7r\u00a7fDouble coins this weekend: ");
        ChatComponentText link = new ChatComponentText("details");
        link.func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.AQUA).func_150228_d(Boolean.valueOf(true)).func_150241_a(new ClickEvent(ClickEvent.Action.OPEN_URL, LINK)).func_150209_a(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (IChatComponent)new ChatComponentText("example.com"))));
        event.func_150257_a((IChatComponent)link);
        event.func_150257_a((IChatComponent)new ChatComponentText(" \u00a77(ends Sunday)"));
        UiChatTest.chat().func_146227_a((IChatComponent)event);
        UiChatTest.say("<\u00a7eLanternLynx\u00a7r> has anyone found the hidden room behind the waterfall on the jungle map yet? I keep falling into the river \u2694");
        UiChatTest.say("\u00a76+25 coins \u00a77(win bonus) \u00a7a\u2714");
    }

    static void open(boolean open) {
        Minecraft.func_71410_x().func_147108_a((GuiScreen)(open ? new GuiChat() : null));
    }

    static void replace(String text) {
        UiChatTest.chat().func_146234_a((IChatComponent)new ChatComponentText(text), 4242);
    }

    static void mention() {
        Minecraft mc = Minecraft.func_71410_x();
        UiChatTest.say("<\u00a7cNetherNova\u00a7r> " + mc.field_71439_g.func_70005_c_() + " nice shot!");
    }

    static void burst(int n, String what) {
        for (int i = 0; i < n; ++i) {
            UiChatTest.say("\u00a77" + what + " " + (i + 1) + " of " + n);
        }
    }

    static String hit(ChatElement element, String clickValue) {
        int[] p = element.windowPointForTest(clickValue);
        if (p == null) {
            return clickValue + ": not drawn (FAIL)";
        }
        IChatComponent c = UiChatTest.chat().func_146236_a(p[0], p[1]);
        ClickEvent click = c == null ? null : c.func_150256_b().func_150235_h();
        HoverEvent hover = c == null ? null : c.func_150256_b().func_150210_i();
        boolean ok = click != null && clickValue.equals(click.func_150668_b()) && hover != null;
        IChatComponent miss = UiChatTest.chat().func_146236_a(Minecraft.func_71410_x().field_71443_c - 5, p[1]);
        return clickValue + ": drawn at " + p[0] + ", " + p[1] + " -> " + (click == null ? "nothing" : click.func_150668_b()) + ", hover " + (hover != null ? "yes" : "no") + ", far right -> " + (miss == null ? "nothing" : "something") + (ok && miss == null ? " (OK)" : " (FAIL)");
    }

    static String link(ChatElement element) {
        IChatComponent c;
        Minecraft mc = Minecraft.func_71410_x();
        if (!mc.field_71474_y.field_74359_p || !mc.field_71474_y.field_74358_q) {
            return "skipped (links or their prompt are off in this game's settings; nothing clicked)";
        }
        int[] p = element.windowPointForTest(LINK);
        IChatComponent iChatComponent = c = p == null ? null : UiChatTest.chat().func_146236_a(p[0], p[1]);
        if (c == null || !(mc.field_71462_r instanceof GuiChat)) {
            return "the link isn't under its drawn place (FAIL)";
        }
        try {
            Method m = ReflectionHelper.findMethod(GuiScreen.class, (Object)mc.field_71462_r, (String[])new String[]{"handleComponentClick", "func_175276_a"}, (Class[])new Class[]{IChatComponent.class});
            m.invoke(mc.field_71462_r, c);
        }
        catch (Exception e) {
            return "could not click it: " + e;
        }
        return "now showing " + (mc.field_71462_r == null ? "nothing" : mc.field_71462_r.getClass().getSimpleName());
    }

    static void settings(boolean change) {
        Minecraft mc = Minecraft.func_71410_x();
        if (change) {
            savedWidth = mc.field_71474_y.field_96692_F;
            savedOpacity = mc.field_71474_y.field_74357_r;
            savedScale = mc.field_71474_y.field_96691_E;
            mc.field_71474_y.field_96692_F = 0.55f;
            mc.field_71474_y.field_74357_r = 0.55f;
            mc.field_71474_y.field_96691_E = 0.8f;
        } else if (savedWidth >= 0.0f) {
            mc.field_71474_y.field_96692_F = savedWidth;
            mc.field_71474_y.field_74357_r = savedOpacity;
            mc.field_71474_y.field_96691_E = savedScale;
            savedWidth = -1.0f;
        }
        UiChatTest.chat().func_146245_b();
    }

    static void scale(float s) {
        Minecraft mc = Minecraft.func_71410_x();
        mc.field_71474_y.field_96691_E = s;
        UiChatTest.chat().func_146245_b();
    }

    static void sleep(boolean asleep) {
        Minecraft mc = Minecraft.func_71410_x();
        ReflectionHelper.setPrivateValue(EntityPlayer.class, (Object)mc.field_71439_g, (Object)asleep, (String[])new String[]{"sleeping", "field_71083_bS"});
        if (asleep) {
            mc.func_147108_a((GuiScreen)new GuiSleepMP());
        } else {
            ReflectionHelper.setPrivateValue(EntityPlayer.class, (Object)mc.field_71439_g, (Object)0, (String[])new String[]{"sleepTimer", "field_71076_b"});
            mc.func_147108_a(null);
        }
    }

    static void type(String text) {
        GuiTextField field = UiChatTest.field();
        if (field != null) {
            field.func_146180_a(text);
        }
    }

    private static GuiTextField field() {
        Minecraft mc = Minecraft.func_71410_x();
        if (!(mc.field_71462_r instanceof GuiChat)) {
            return null;
        }
        return (GuiTextField)ReflectionHelper.getPrivateValue(GuiChat.class, (Object)((GuiChat)mc.field_71462_r), (String[])new String[]{"inputField", "field_146415_a"});
    }

    static String caret(float fraction) {
        Minecraft mc = Minecraft.func_71410_x();
        GuiTextField f = UiChatTest.field();
        if (f == null) {
            return "no chat open (FAIL)";
        }
        int x = f.field_146209_f + Math.round((float)f.func_146200_o() * fraction);
        int y = f.field_146210_g + 4;
        int before = f.func_146198_h();
        try {
            Method m = ReflectionHelper.findMethod(GuiChat.class, (Object)((GuiChat)mc.field_71462_r), (String[])new String[]{"mouseClicked", "func_73864_a"}, (Class[])new Class[]{Integer.TYPE, Integer.TYPE, Integer.TYPE});
            m.invoke(mc.field_71462_r, x, y, 0);
        }
        catch (Exception e) {
            return "could not click: " + e;
        }
        int after = f.func_146198_h();
        return "clicked at " + x + ", " + y + ": caret " + before + " -> " + after + " of " + f.func_146179_b().length() + (after != before && after > 0 && after < f.func_146179_b().length() ? " (OK)" : " (FAIL)");
    }

    static String select(int n) {
        GuiTextField f = UiChatTest.field();
        if (f == null) {
            return "no chat open (FAIL)";
        }
        f.func_146190_e(n);
        f.func_146199_i(0);
        String s = f.func_146207_c();
        return "selected \"" + s + "\"" + (s.length() == n ? " (OK)" : " (FAIL)");
    }

    static void addHistory(String text) {
        UiChatTest.chat().func_146239_a(text);
    }

    static String historyUp(String expected) {
        Minecraft mc = Minecraft.func_71410_x();
        GuiTextField f = UiChatTest.field();
        if (f == null) {
            return "no chat open (FAIL)";
        }
        ((GuiChat)mc.field_71462_r).func_146402_a(-1);
        String now = f.func_146179_b();
        return "\u2191: \"" + now + "\"" + (now.equals(expected) ? " (OK)" : " (FAIL: wanted \"" + expected + "\")");
    }

    static String island(ChatElement element) {
        float[] b = FuriahsVisuals.instance.getWaterMark().islandBounds();
        float[] r = element.typingRow();
        if (b == null) {
            return "island not showing";
        }
        String where = String.format(Locale.ROOT, "island %.1f, %.1f to %.1f, %.1f", Float.valueOf(b[0]), Float.valueOf(b[1]), Float.valueOf(b[0] + b[2]), Float.valueOf(b[1] + b[3]));
        if (r == null) {
            return where + ", no typing row";
        }
        boolean overX = b[0] < r[2] && b[0] + b[2] > r[0];
        boolean above = b[1] + b[3] <= r[1] + 0.5f;
        boolean below = b[1] >= r[3] - 0.5f;
        return where + String.format(Locale.ROOT, ", row %.1f, %.1f to %.1f, %.1f", Float.valueOf(r[0]), Float.valueOf(r[1]), Float.valueOf(r[2]), Float.valueOf(r[3])) + (!overX ? ", beside it" : (above ? ", above it (OK)" : (below ? ", below it (OK)" : ", over it (FAIL)")));
    }
}


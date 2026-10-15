/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ChatLine
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.event.ClickEvent
 *  net.minecraft.event.ClickEvent$Action
 *  net.minecraft.event.HoverEvent
 *  net.minecraft.event.HoverEvent$Action
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.ChatStyle
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.module.ui.chat;

import com.furiah.visuals.core.ClientClock;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.chat.ChatElement;
import com.furiah.visuals.module.ui.chat.ChatRenderer;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

final class ChatPreviewWidget
extends RowWidget {
    private static final float BOX_H = 180.0f;
    private static final String[] TESTS = new String[]{"Open / Close", "New message", "Burst", "Replace", "Repeat", "Scroll up"};
    private static final String[] CHATTER = new String[]{"<\u00a7aMossyMoth\u00a7r> anyone up for a duel?", "<\u00a7bAuroraSky\u00a7r> gg! that was close", "\u00a76+25 coins \u00a77(win bonus)", "<\u00a7eLanternLynx\u00a7r> has anyone found the hidden room behind the waterfall on the jungle map yet? I keep falling into the river", "<\u00a7dQuartzQuill\u00a7r> brb, getting snacks", "\u00a7a\u2714 \u00a77Your party is ready.", "<\u00a79TidalTern\u00a7r> who placed all these torches", "<\u00a7cEmberElk\u00a7r> the bridge is done \u2694"};
    private final ChatElement element;
    private final ChatRenderer renderer = new ChatRenderer();
    private final HudLook look = new HudLook();
    private final Pill[] pills = new Pill[TESTS.length];
    private final List<ChatLine> lines = new ArrayList<ChatLine>();
    private final Random random = new Random(5L);
    private final ChatRenderer.Frame frame = new ChatRenderer.Frame();
    private final long start = ClientClock.nanos();
    private boolean open = true;
    private int said;
    private int loading = 20;
    private float testsH = 20.0f;
    private long lastFrame;

    ChatPreviewWidget(ChatElement element) {
        this.element = element;
        for (int i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        element.lastPreview = this;
        this.add(ChatPreviewWidget.welcome(), 0);
        this.add(ChatPreviewWidget.text("<\u00a7aMossyMoth\u00a7r> anyone up for a duel?"), 0);
        this.add(ChatPreviewWidget.text("\u00a76+25 coins \u00a77(win bonus)"), 0);
        this.add(ChatPreviewWidget.text("<\u00a7bAuroraSky\u00a7r> gg! that was close"), 0);
        this.add(ChatPreviewWidget.event(), 0);
        this.add(ChatPreviewWidget.text("<\u00a7eLanternLynx\u00a7r> has anyone found the hidden room behind the waterfall on the jungle map yet? I keep falling into the river"), 0);
        this.add(ChatPreviewWidget.text("<\u00a7cNetherNova\u00a7r> " + ChatPreviewWidget.myName() + " nice shot!"), 0);
    }

    private static String myName() {
        Minecraft mc = Minecraft.func_71410_x();
        return mc.field_71439_g != null ? mc.field_71439_g.func_70005_c_() : mc.func_110432_I().func_111285_a();
    }

    private int ticks() {
        return (int)((ClientClock.nanos() - this.start) / 50000000L);
    }

    private void add(IChatComponent c, int id) {
        if (id != 0) {
            for (int i = 0; i < this.lines.size(); ++i) {
                if (this.lines.get(i).func_74539_c() != id) continue;
                this.lines.remove(i);
                break;
            }
        }
        this.lines.add(0, new ChatLine(this.ticks(), c, id));
        while (this.lines.size() > 100) {
            this.lines.remove(this.lines.size() - 1);
        }
    }

    private static IChatComponent text(String s) {
        return new ChatComponentText(s);
    }

    private static IChatComponent welcome() {
        ChatComponentText c = new ChatComponentText("\u00a77[\u00a7bServer\u00a77] \u00a7fWelcome back! Type ");
        ChatComponentText cmd = new ChatComponentText("/help");
        cmd.func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.YELLOW).func_150241_a(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/help")).func_150209_a(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (IChatComponent)new ChatComponentText("Click to type /help"))));
        c.func_150257_a((IChatComponent)cmd);
        c.func_150257_a((IChatComponent)new ChatComponentText("\u00a7f for commands."));
        return c;
    }

    private static IChatComponent event() {
        ChatComponentText c = new ChatComponentText("\u00a7d\u00a7lEVENT \u00a7r\u00a7fDouble coins this weekend: ");
        ChatComponentText link = new ChatComponentText("details");
        link.func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.AQUA).func_150228_d(Boolean.valueOf(true)).func_150241_a(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://example.com/event")).func_150209_a(new HoverEvent(HoverEvent.Action.SHOW_TEXT, (IChatComponent)new ChatComponentText("example.com/event"))));
        c.func_150257_a((IChatComponent)link);
        return c;
    }

    @Override
    public float height() {
        return 186.0f + this.testsH + 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        float bx = this.x;
        float by = this.y;
        float bw = this.w;
        float bh = 180.0f;
        Ui.gradientV(bx, by, bw, bh, 8.0f, -8411430, -10843586);
        float menuPx = Ui.px;
        Minecraft mc = Minecraft.func_71410_x();
        float sf = new ScaledResolution(mc).func_78325_e();
        float size = this.element.scale.getFloat();
        float scale = Math.max(0.05f, mc.field_71474_y.field_96691_E) * size;
        ScaledResolution res = new ScaledResolution(mc);
        float chatW = Math.max(20.0f, Math.min(this.element.width.getFloat() * size, (float)res.func_78326_a() - 4.0f));
        float wantW = chatW + 10.0f;
        float wantH = 100.0f * scale + 30.0f;
        float fit = Math.min(1.0f, Math.min((bw - 8.0f) * menuPx / (wantW * sf), (bh - 6.0f) * menuPx / (wantH * sf)));
        float unitPx = sf * fit;
        float u = unitPx / menuPx;
        float inputH = 16.0f;
        long now = ClientClock.nanos();
        float realDt = this.lastFrame == 0L ? 0.0f : Math.min(0.1f, (float)(now - this.lastFrame) / 1.0E9f);
        this.lastFrame = now;
        this.frame.scale = scale;
        this.frame.left = 2.0f;
        this.frame.bottom = 0.0f;
        this.frame.chatWidth = chatW;
        this.frame.heightOpen = Math.min(this.element.heightOpen.getFloat(), (bh / u - inputH - 14.0f) / scale);
        this.frame.heightClosed = Math.min(this.element.heightClosed.getFloat(), this.frame.heightOpen);
        this.frame.open = this.open;
        this.frame.ticks = (float)(ClientClock.nanos() - this.start) / 5.0E7f;
        this.frame.opacity = mc.field_71474_y.field_74357_r * 0.9f + 0.1f;
        this.frame.colors = mc.field_71474_y.field_74344_o;
        boolean inBox = this.element.rowInBox();
        this.frame.rowFull = inBox ? 13.0f / scale : 0.0f;
        this.frame.rowIn = inBox ? this.renderer.openAmount() : 0.0f;
        this.frame.row = this.frame.rowFull * Easing.outCubic(this.frame.rowIn);
        Ui.pushScissor(bx, by, bw, bh);
        float chatBottom = by + bh - inputH * u - 4.0f * u;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)bx, (float)chatBottom, (float)0.0f);
        GlStateManager.func_179152_a((float)(u * scale), (float)(u * scale), (float)1.0f);
        float savedOffset = Ui.offsetY;
        Ui.px = unitPx * scale;
        Ui.offsetY = savedOffset * menuPx / Ui.px + chatBottom * menuPx / Ui.px;
        try {
            ChatRenderer.Style st = this.element.style();
            HudLook l = this.element.updateLook(this.look, Ui.px, realDt);
            l.glass = false;
            this.renderer.sync(this.lines, st, this.ticks(), System.currentTimeMillis(), ClientClock.millis());
            this.renderer.draw(st, this.frame, l, realDt, this.element.speed(), l.colors.accent, false);
        }
        finally {
            Ui.px = menuPx;
            Ui.offsetY = savedOffset;
            GlStateManager.func_179121_F();
            ChatPreviewWidget.restoreMenuState();
        }
        float open = this.renderer.openAmount();
        if (open > 0.01f) {
            float fy;
            float fx;
            GlStateManager.func_179094_E();
            float e = Easing.outCubic(open);
            if (inBox) {
                GlStateManager.func_179109_b((float)bx, (float)chatBottom, (float)0.0f);
                fx = this.frame.left + 4.0f;
                fy = ChatRenderer.rowTop() * scale + 3.0f + (1.0f - e) * 5.0f;
            } else {
                GlStateManager.func_179109_b((float)bx, (float)(by + bh - inputH * u - 1.0f * u), (float)0.0f);
                fx = 4.0f;
                fy = 4.0f + (1.0f - e) * 5.0f;
            }
            GlStateManager.func_179152_a((float)u, (float)u, (float)1.0f);
            Ui.px = unitPx;
            try {
                HudLook l = this.element.updateLook(this.look, unitPx, 0.0f);
                l.glass = false;
                if (!inBox) {
                    Ui.rect(2.0f, fy - 2.0f, bw / u - 4.0f, 12.0f, ColorUtil.mulAlpha(Integer.MIN_VALUE, e));
                }
                String typed = "gg everyone";
                int alpha = Math.max(4, Math.round(255.0f * e));
                mc.field_71466_p.func_175063_a(typed, fx, fy, alpha << 24 | 0xE0E0E0);
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                float cx = fx + (float)mc.field_71466_p.func_78256_a(typed);
                float t = (float)(now - this.start) / 1.0E9f;
                float blink = Easing.smoothstep(0.2f, 0.8f, 0.5f + 0.5f * (float)Math.cos((double)t * Math.PI * 2.0 / (double)1.06f));
                if (inBox) {
                    float cw = Math.max(1.0f, (float)Math.round(unitPx * 0.5f)) / unitPx;
                    Ui.roundRect(cx, fy - 1.0f, cw, 10.0f, cw / 2.0f, ColorUtil.mulAlpha(l.colors.accent | 0xFF000000, blink * e));
                } else if (blink > 0.5f) {
                    mc.field_71466_p.func_175063_a("_", cx, fy, alpha << 24 | 0xE0E0E0);
                    GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                }
            }
            finally {
                Ui.px = menuPx;
                GlStateManager.func_179121_F();
                ChatPreviewWidget.restoreMenuState();
            }
        }
        Ui.popScissor();
        if (fit < 0.99f) {
            String label = Math.round(fit * 100.0f) + "% of its size";
            float lw = Ui.width(label, 7.6f) + 12.0f;
            Ui.roundRect(bx + bw - lw - 5.0f, by + 5.0f, lw, 13.0f, 6.5f, -1946157056);
            Ui.textMiddle(label, bx + bw - lw + 1.0f, by + 11.5f, 7.6f, -251658241, false);
        }
        float tx = this.x;
        float ty = this.y + 180.0f + 6.0f;
        for (int i = 0; i < TESTS.length; ++i) {
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, TESTS[i]);
            this.pills[i].draw(TESTS[i], mx, my, dt, accent, i == 0 && this.open, true);
            tx += tw + 5.0f;
        }
        this.testsH = ty - (this.y + 180.0f + 6.0f) + 20.0f;
    }

    private static void restoreMenuState() {
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        GlStateManager.func_179118_c();
        GlStateManager.func_179098_w();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            this.test(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void test(int i) {
        switch (i) {
            case 0: {
                boolean bl = this.open = !this.open;
                if (this.open) break;
                this.renderer.scrollToBottom();
                break;
            }
            case 1: {
                this.add(ChatPreviewWidget.text(CHATTER[this.said++ % CHATTER.length]), 0);
                break;
            }
            case 2: {
                for (int k = 0; k < 12; ++k) {
                    this.add(ChatPreviewWidget.text("\u00a77[\u00a7bServer\u00a77] \u00a7fLoading chunk " + (k + 1) + " of 12\u2026"), 0);
                }
                break;
            }
            case 3: {
                this.loading = Math.min(100, this.loading + 20 + this.random.nextInt(10));
                this.add(ChatPreviewWidget.text("\u00a77Loading map\u2026 " + (this.loading >= 100 ? "\u00a7aDone!" : "\u00a7e" + this.loading + "%")), 4242);
                if (this.loading < 100) break;
                this.loading = 0;
                break;
            }
            case 4: {
                this.add(ChatPreviewWidget.text("\u00a7cYou can't place blocks here."), 0);
                break;
            }
            case 5: {
                if (!this.open) {
                    this.open = true;
                }
                this.renderer.scrollBy(3);
                break;
            }
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int i = 0; i < TESTS.length; ++i) {
            if (!this.pills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "Opens or closes the chat (closed, old messages fade on vanilla's timing)";
                }
                case 1: {
                    return "Someone says something: it slides in, the rest moves up";
                }
                case 2: {
                    return "Twelve messages at once: shown at once, so nothing lags behind";
                }
                case 3: {
                    return "A message updated in place: it crossfades";
                }
                case 4: {
                    return "The same message again (stacked as \u00d72, \u00d73\u2026 with Stack Repeats on)";
                }
            }
            return "Scrolls up three lines (then new messages show the pill, with New Messages Pill on)";
        }
        return null;
    }
}


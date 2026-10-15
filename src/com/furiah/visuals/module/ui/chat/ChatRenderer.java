/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ChatLine
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.event.ClickEvent
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.IChatComponent
 */
package com.furiah.visuals.module.ui.chat;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.module.ui.chat.ChatWrap;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

final class ChatRenderer {
    static final int PANEL = 0;
    static final int BUBBLES = 1;
    static final int NONE = 2;
    private final List<Message> messages = new ArrayList<Message>();
    private final List<Message> next = new ArrayList<Message>();
    private final Map<ChatLine, Message> known = new IdentityHashMap<ChatLine, Message>();
    private int seenSize = -1;
    private ChatLine seenHead;
    private ChatLine seenTail;
    private boolean seenStack;
    private boolean seenMentions;
    private String seenName = "";
    private boolean initial = true;
    private final long[] arrivals = new long[6];
    private int arrivalAt;
    private int layoutVersion;
    private float layoutWidth = -1.0f;
    private float layoutPx = -1.0f;
    private boolean layoutMod;
    private boolean layoutStamps;
    private boolean layoutColors = true;
    private boolean layoutTwelve;
    private float stampW;
    private float scrollTarget;
    private final Spring scroll = new Spring();
    private int unseen;
    private float pillShown;
    private float openT;
    private boolean wasOpen;
    float lineH = 9.0f;
    float contentH;
    float viewOpen;
    float viewClosed;
    float textX;
    float textW;
    float panelX;
    float panelY;
    float panelW;
    float panelH;
    float panelA;
    float barX;
    float barY;
    float barW;
    float barH;
    float trackY;
    float trackH;
    boolean barShown;
    float pillX;
    float pillY;
    float pillW;
    float pillH;
    private int hitCount;
    private float[] hitTop = new float[48];
    private float[] hitX = new float[48];
    private ChatWrap.Line[] hitLine = new ChatWrap.Line[48];
    private int drawCount;
    private Message[] drawMsg = new Message[48];
    private int[] drawIndex = new int[48];
    private float[] drawTop = new float[48];
    private float[] drawVis = new float[48];
    private boolean snapPositions;
    private List<Message> keep;
    private static final float BUBBLE_PAD = 1.5f;
    private static final float BUBBLE_GAP = 2.0f;
    private static final float PANEL_PAD = 2.0f;
    private boolean moving;
    private boolean barHover;
    private boolean barDrag;
    private float barShownT;

    ChatRenderer() {
    }

    void sync(List<ChatLine> source, Style st, int ticks, long nowMs, long clockMs) {
        int i;
        String name;
        int n = source.size();
        ChatLine head = n > 0 ? source.get(0) : null;
        ChatLine tail = n > 0 ? source.get(n - 1) : null;
        String string = name = st.myName == null ? "" : st.myName;
        if (n == this.seenSize && head == this.seenHead && tail == this.seenTail && st.stack == this.seenStack && st.mentions == this.seenMentions && name.equals(this.seenName)) {
            return;
        }
        boolean rebuild = st.stack != this.seenStack || st.mentions != this.seenMentions || !name.equals(this.seenName);
        this.seenSize = n;
        this.seenHead = head;
        this.seenTail = tail;
        this.seenStack = st.stack;
        this.seenMentions = st.mentions;
        this.seenName = name;
        if (rebuild) {
            this.messages.clear();
            this.initial = true;
        }
        this.known.clear();
        Message oldNewest = this.messages.isEmpty() ? null : this.messages.get(0);
        for (Message m : this.messages) {
            m.seen = false;
            for (ChatLine l : m.sources) {
                this.known.put(l, m);
            }
        }
        this.next.clear();
        ArrayList<Message> fresh = null;
        Message prev = null;
        int addedLive = 0;
        for (i = n - 1; i >= 0; --i) {
            ChatLine l = source.get(i);
            Message m = this.known.get(l);
            if (m != null && m == prev) {
                m.sources.add(l);
                continue;
            }
            if (m != null && !m.seen) {
                m.seen = true;
                m.sources.clear();
                m.sources.add(l);
                this.next.add(m);
                prev = m;
                continue;
            }
            if (st.stack && prev != null && prev.id == 0 && l.func_74539_c() == 0 && prev.key().equals(l.func_151461_a().func_150254_d())) {
                prev.sources.add(l);
                prev.counter = Math.max(prev.counter, l.func_74540_b());
                prev.time = ChatRenderer.timeOf(l, ticks, nowMs);
                if (this.initial) continue;
                prev.pop = 0.0f;
                continue;
            }
            m = new Message(l);
            m.seen = true;
            m.time = ChatRenderer.timeOf(l, ticks, nowMs);
            boolean bl = m.mention = st.mentions && ChatRenderer.mentions(m.component.func_150260_c(), name);
            if (!this.initial) {
                m.appear = 0.0f;
                ++addedLive;
                if (fresh == null) {
                    fresh = new ArrayList<Message>(4);
                }
                fresh.add(m);
            }
            this.next.add(m);
            prev = m;
        }
        this.messages.clear();
        for (i = this.next.size() - 1; i >= 0; --i) {
            Message m = this.next.get(i);
            m.count = m.sources.size();
            this.messages.add(m);
        }
        this.next.clear();
        if (fresh != null) {
            boolean burst = this.noteArrivals(fresh.size(), clockMs);
            for (Message m : fresh) {
                if (burst) {
                    m.appear = 1.0f;
                }
                if (m.id == 0 || oldNewest == null || oldNewest.id != m.id || oldNewest.seen || this.messages.get(0) != m || oldNewest.lines == null) continue;
                m.oldLines = oldNewest.lines;
                m.replace = 0.0f;
                m.appear = 1.0f;
                m.y.snap(oldNewest.y.value);
            }
            if (burst) {
                this.snapPositions = true;
            }
            if (this.scrollTarget > 0.5f) {
                this.keep = fresh;
                this.snapPositions = true;
                this.unseen += addedLive;
            }
        }
        this.initial = false;
    }

    private boolean noteArrivals(int count, long nowMs) {
        for (int i = 0; i < count; ++i) {
            this.arrivals[this.arrivalAt] = nowMs;
            this.arrivalAt = (this.arrivalAt + 1) % this.arrivals.length;
        }
        long oldest = this.arrivals[this.arrivalAt];
        return oldest != 0L && nowMs - oldest < 250L;
    }

    private static long timeOf(ChatLine l, int ticks, long nowMs) {
        return nowMs - (long)Math.max(0, ticks - l.func_74540_b()) * 50L;
    }

    static boolean mentions(String text, String name) {
        if (name == null || name.length() < 2) {
            return false;
        }
        String plain = EnumChatFormatting.func_110646_a((String)text);
        String lower = plain.toLowerCase(Locale.ROOT);
        String n = name.toLowerCase(Locale.ROOT);
        int at = lower.indexOf(n);
        while (at >= 0) {
            boolean wordEnd;
            int end = at + n.length();
            boolean wordStart = at == 0 || !ChatRenderer.isNameChar(lower.charAt(at - 1));
            boolean bl = wordEnd = end >= lower.length() || !ChatRenderer.isNameChar(lower.charAt(end));
            if (wordStart && wordEnd) {
                int after;
                int n2 = after = end < lower.length() ? (int)lower.charAt(end) : 32;
                if (after != 62 && after != 58 && after != 187) {
                    return true;
                }
            }
            at = lower.indexOf(n, at + 1);
        }
        return false;
    }

    private static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    void clear() {
        this.messages.clear();
        this.seenSize = -1;
        this.seenTail = null;
        this.seenHead = null;
        this.initial = true;
        this.scrollTarget = 0.0f;
        this.scroll.snap(0.0f);
        this.unseen = 0;
        this.openT = 0.0f;
    }

    void scrollBy(int lines) {
        this.scrollTarget = Math.max(0.0f, this.scrollTarget + (float)lines * this.lineH);
        this.clampScroll();
    }

    void scrollToBottom() {
        this.scrollTarget = 0.0f;
        this.unseen = 0;
    }

    void scrollToFraction(float t) {
        this.scrollTarget = Easing.clamp01(t) * Math.max(0.0f, this.contentH - this.viewOpen);
        this.scroll.snap(this.scrollTarget);
        if (this.scrollTarget < 0.5f) {
            this.unseen = 0;
        }
    }

    private void clampScroll() {
        float max = Math.max(0.0f, this.contentH - this.viewOpen);
        this.scrollTarget = Math.max(0.0f, Math.min(max, this.scrollTarget));
        if (this.scrollTarget < 0.5f) {
            this.unseen = 0;
        }
    }

    float scrollTarget() {
        return this.scrollTarget;
    }

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private static float width(Style st, String s) {
        return st.modFont ? HudFont.width(s) : (float)ChatRenderer.font().func_78256_a(s);
    }

    private void layout(Style st, Frame f) {
        float pad = ChatRenderer.padX(st);
        float stamp = st.timestamps ? ChatRenderer.width(st, "00:00") + 4.0f : 0.0f;
        float full = (float)Math.floor(f.chatWidth / f.scale);
        float w = (pad > 0.0f ? full + 4.0f - 2.0f * pad : full) - stamp;
        if (Math.abs(w - this.layoutWidth) > 0.01f || st.modFont != this.layoutMod || st.modFont && Ui.px != this.layoutPx || st.timestamps != this.layoutStamps || f.colors != this.layoutColors || st.twelveHour != this.layoutTwelve) {
            this.layoutWidth = w;
            this.layoutMod = st.modFont;
            this.layoutPx = Ui.px;
            this.layoutStamps = st.timestamps;
            this.layoutColors = f.colors;
            this.layoutTwelve = st.twelveHour;
            ++this.layoutVersion;
        }
        this.stampW = stamp;
        this.textW = w;
        ChatWrap.Measure m = st.modFont ? ChatWrap.MOD : ChatWrap.VANILLA;
        for (Message msg : this.messages) {
            if (msg.layoutVersion != this.layoutVersion || msg.lines == null || msg.fittedCount != msg.count) {
                msg.lines = ChatWrap.wrap(msg.component, w, m, f.colors);
                if (msg.count > 1) {
                    ChatWrap.Line last = msg.lines.get(msg.lines.size() - 1);
                    if (last.width + this.counterWidth(st, msg.count) > w) {
                        msg.lines = ChatWrap.wrap(msg.component, w - this.counterWidth(st, msg.count), m, f.colors);
                    }
                }
                msg.widest = 0.0f;
                for (ChatWrap.Line l : msg.lines) {
                    msg.widest = Math.max(msg.widest, l.width);
                }
                if (msg.count > 1) {
                    msg.widest = Math.max(msg.widest, msg.lines.get((int)(msg.lines.size() - 1)).width + this.counterWidth(st, msg.count));
                }
                msg.layoutVersion = this.layoutVersion;
                msg.fittedCount = msg.count;
                msg.stamp = null;
            }
            if (!st.timestamps || msg.stamp != null) continue;
            msg.stamp = ChatRenderer.stamp(msg.time, st.twelveHour);
        }
    }

    private static String stamp(long time, boolean twelve) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);
        int h = c.get(11);
        int min = c.get(12);
        if (twelve) {
            h = h % 12 == 0 ? 12 : h % 12;
        }
        return (twelve ? Integer.toString(h) : (h < 10 ? "0" : "") + h) + ":" + (min < 10 ? "0" : "") + min;
    }

    private float counterWidth(Style st, int count) {
        return ChatRenderer.width(st, "\u00d7" + count) + 7.0f;
    }

    private static float padX(Style st) {
        return st.background != 2 && (st.themed || st.background == 1) ? 3.0f : 0.0f;
    }

    private float messageHeight(Style st, Message m) {
        float h = (float)m.lines.size() * this.lineH;
        return st.background == 1 ? h + 3.0f + 2.0f : h;
    }

    static float[] openBox(Style st, Frame f) {
        float lineH = 9.0f + st.spacing;
        float view = (float)Math.max(1, (int)(f.heightOpen / lineH)) * lineH;
        float w = ChatRenderer.padX(st) > 0.0f ? (float)Math.floor(f.chatWidth / f.scale) + 4.0f : (float)Math.ceil(f.chatWidth / f.scale) + 4.0f;
        return new float[]{w, view + 2.0f, 2.0f + f.rowFull};
    }

    static float rowTop() {
        return 2.0f;
    }

    static float boxExtra(Frame f) {
        return 4.0f + f.rowFull;
    }

    boolean visible() {
        return this.panelA > 0.003f || this.drawCount > 0;
    }

    boolean wantsClip() {
        if (this.moving || this.openT > 0.0f && this.openT < 1.0f) {
            return true;
        }
        for (Message m : this.messages) {
            if (!(m.appear < 1.0f) && m.y.isStarted()) continue;
            return true;
        }
        return false;
    }

    void draw(Style st, Frame f, HudLook look, float dt, float speed, int accent, boolean clip) {
        int i;
        this.lineH = 9.0f + st.spacing;
        this.layout(st, f);
        boolean instant = speed <= 0.0f;
        float omega = 26.0f * Math.max(0.3f, speed);
        float left = f.left / f.scale;
        float pad = ChatRenderer.padX(st);
        this.textX = left + pad + this.stampW;
        this.contentH = 0.0f;
        for (Message message : this.messages) {
            message.height = this.messageHeight(st, message);
            this.contentH += message.height;
        }
        this.viewOpen = (float)Math.max(1, (int)(f.heightOpen / this.lineH)) * this.lineH;
        this.viewClosed = (float)Math.max(1, (int)(f.heightClosed / this.lineH)) * this.lineH;
        if (!f.open && this.wasOpen) {
            this.scrollToBottom();
        }
        this.wasOpen = f.open;
        if (this.keep != null) {
            float added = 0.0f;
            for (Message message : this.keep) {
                if (message.lines == null || !this.messages.contains(message)) continue;
                added += message.height;
                message.appear = 1.0f;
            }
            this.scrollTarget += added;
            this.scroll.snap(this.scroll.value + added);
            this.keep = null;
        }
        this.clampScroll();
        if (instant || this.snapPositions) {
            this.scroll.snap(this.scrollTarget);
        } else {
            this.scroll.update(this.scrollTarget, omega * 0.8f, dt);
        }
        float sc = this.scroll.value;
        this.openT = instant ? (f.open ? 1.0f : 0.0f) : Easing.clamp01(this.openT + (f.open ? dt * speed / 0.18f : -dt * speed / 0.15f));
        this.moving = !instant && !this.snapPositions && Math.abs(this.scroll.value - this.scrollTarget) > 0.01f;
        float f2 = 0.0f;
        for (Message m : this.messages) {
            if (!m.y.isStarted()) {
                m.y.snap(m.appear < 1.0f ? -m.height : f2);
            }
            if (instant || this.snapPositions) {
                m.y.snap(f2);
            } else {
                m.y.update(f2, omega, dt);
                if (m.y.value != f2) {
                    this.moving = true;
                }
            }
            f2 += m.height;
            m.appear = instant ? 1.0f : Math.min(1.0f, m.appear + dt * speed / 0.2f);
            m.pop = instant ? 1.0f : Math.min(1.0f, m.pop + dt * speed / 0.32f);
            float f3 = m.replace = instant ? 1.0f : Math.min(1.0f, m.replace + dt * speed / 0.24f);
            if (!(m.replace >= 1.0f)) continue;
            m.oldLines = null;
        }
        this.snapPositions = false;
        this.drawCount = 0;
        this.hitCount = 0;
        float f4 = 0.0f;
        float maxK = Math.max(1.0f, this.viewOpen / this.lineH - 1.0f);
        for (Message m : this.messages) {
            float msgBottom = -m.y.value + sc;
            float topOfMsg = msgBottom - m.height;
            if (topOfMsg > this.lineH * 2.0f) continue;
            if (msgBottom < -Math.max(this.viewOpen, this.viewClosed) - this.lineH * 2.0f) break;
            float age = f.ticks - (float)m.counter;
            float closedAge = age >= 200.0f ? 0.0f : ChatRenderer.sq(Easing.clamp01((1.0f - age / 200.0f) * 10.0f));
            float inner = st.background == 1 ? msgBottom - 1.5f : msgBottom;
            for (int li = m.lines.size() - 1; li >= 0; --li) {
                float row;
                float p;
                float e;
                float bottomOfLine = inner - (float)(m.lines.size() - 1 - li) * this.lineH;
                float top = bottomOfLine - this.lineH;
                float openVis = this.edge(top, bottomOfLine, -this.viewOpen, 0.0f);
                float closedVis = closedAge * this.edge(top, bottomOfLine, -this.viewClosed, 0.0f);
                float vis = closedVis + (openVis - closedVis) * (e = Easing.smoothstep(0.0f, 1.0f, p = Easing.clamp01(this.openT * 1.6f - 0.6f * ((row = Math.max(0.0f, Math.min(maxK, -bottomOfLine / this.lineH))) / maxK))));
                if (vis <= 0.003f) continue;
                f4 += this.lineH * vis;
                this.add(m, li, top, vis);
            }
        }
        boolean onLight = st.themed && st.background != 2 && look.colors.light && look.background && st.bgOpacity > 0.5f;
        int base = onLight || st.themed && st.background != 2 && look.background && st.bgOpacity > 0.5f ? look.colors.text | 0xFF000000 : -1;
        float bgAlpha = f.opacity * st.bgOpacity;
        this.panelX = left;
        this.panelW = pad > 0.0f ? this.textW + this.stampW + pad * 2.0f : (float)Math.ceil(f.chatWidth / f.scale) + 4.0f;
        float msgH = f4 > 0.0f ? f4 + 4.0f : 0.0f;
        float row = f.row;
        boolean inPanel = st.background == 0 && st.themed;
        this.panelH = msgH + (inPanel ? row : 0.0f);
        this.panelY = msgH > 0.0f ? 2.0f - msgH : 2.0f;
        this.panelA = Math.min(1.0f, f4 / this.lineH);
        if (inPanel && row > 0.0f) {
            this.panelA = Math.max(this.panelA, f.rowIn);
        }
        float r = Math.min(look.radius, 6.0f);
        if (inPanel && this.panelH > 0.5f) {
            HudPanel.background(this.panelX, this.panelY, this.panelW, this.panelH, r, look, this.panelA * bgAlpha);
            if (row > 0.5f && msgH > 0.0f) {
                float hair = Math.max(1.0f, (float)Math.round(Ui.px * 0.5f)) / Ui.px;
                Ui.rect(this.panelX + 4.0f, 2.0f - hair / 2.0f, this.panelW - 8.0f, hair, ColorUtil.mulAlpha(look.colors.separator, f.rowIn * bgAlpha));
            }
        } else if (row > 0.5f && st.themed) {
            float rr = Math.min(Math.max(r, 3.0f), (row - 1.0f) / 2.0f);
            HudPanel.background(this.panelX, 3.0f, this.panelW, row - 1.0f, rr, look, f.rowIn * Math.max(0.6f, bgAlpha));
            HudPanel.foreground(this.panelX, 3.0f, this.panelW, row - 1.0f, rr, look, f.rowIn * Math.max(0.6f, bgAlpha));
        }
        if (clip) {
            float view = this.openT > 0.0f ? this.viewOpen : this.viewClosed;
            float below = st.background == 1 ? 4.0f : 2.0f;
            float above = view + 2.0f + (st.background == 1 ? 5.0f : 1.0f);
            Ui.pushScissor(this.panelX - 6.0f, -above, this.panelW + 12.0f, above + below);
        }
        for (int i2 = 0; i2 < this.drawCount; ++i2) {
            Message m = this.drawMsg[i2];
            int li = this.drawIndex[i2];
            float vis = this.drawVis[i2];
            float top = this.drawTop[i2];
            float a = vis * Easing.outCubic(m.appear);
            if (st.background == 0 && !st.themed) {
                Ui.rect(left, top, this.panelW, this.lineH, ColorUtil.mulAlpha(Integer.MIN_VALUE, a * bgAlpha));
            } else if (st.background == 1 && li == m.lines.size() - 1) {
                this.drawBubble(st, look, m, top, a * bgAlpha, left, r);
            }
            if (!m.mention || li != m.lines.size() - 1) continue;
            this.drawMention(st, m, top + this.lineH, a, left, accent);
        }
        HudFont.setOnLight(onLight);
        if (st.modFont) {
            HudFont.beginBatch();
        }
        boolean anyMoving = false;
        for (i = 0; i < this.drawCount; ++i) {
            Message m = this.drawMsg[i];
            if (m.appear < 1.0f) {
                anyMoving = true;
                continue;
            }
            this.drawLine(st, m, this.drawIndex[i], this.drawTop[i], this.drawVis[i] * f.opacity, base, 0.0f);
        }
        if (st.modFont) {
            HudFont.endBatch();
        }
        if (anyMoving) {
            for (i = 0; i < this.drawCount; ++i) {
                Message m = this.drawMsg[i];
                if (m.appear >= 1.0f) continue;
                float e = Easing.outCubic(m.appear);
                float s = 0.96f + 0.04f * e;
                float ax = left;
                float ay = this.drawTop[i] + this.lineH;
                GlStateManager.func_179094_E();
                GlStateManager.func_179109_b((float)ax, (float)ay, (float)0.0f);
                GlStateManager.func_179152_a((float)s, (float)s, (float)1.0f);
                GlStateManager.func_179109_b((float)(-ax), (float)(-ay), (float)0.0f);
                this.drawLine(st, m, this.drawIndex[i], this.drawTop[i], this.drawVis[i] * f.opacity * e, base, -(1.0f - e) * 10.0f);
                GlStateManager.func_179121_F();
            }
        }
        for (i = 0; i < this.drawCount; ++i) {
            Message m = this.drawMsg[i];
            if (m.count <= 1 || this.drawIndex[i] != m.lines.size() - 1) continue;
            this.drawCounter(st, m, this.drawTop[i], this.drawVis[i] * f.opacity, accent);
        }
        HudFont.setOnLight(false);
        if (clip) {
            Ui.popScissor();
        }
        if (st.background == 0 && st.themed && this.panelH > 0.5f) {
            HudPanel.foreground(this.panelX, this.panelY, this.panelW, this.panelH, r, look, this.panelA * bgAlpha);
        }
        this.drawScrollbar(st, look, f, accent, dt, speed);
        this.drawPill(st, look, f, accent, dt, speed);
        if (f.open) {
            for (i = 0; i < this.drawCount; ++i) {
                Message m = this.drawMsg[i];
                if (this.drawVis[i] * Easing.outCubic(m.appear) < 0.5f || this.drawTop[i] < -this.viewOpen - 0.5f || this.drawTop[i] + this.lineH > 0.5f) continue;
                if (this.hitCount == this.hitLine.length) {
                    this.hitTop = Arrays.copyOf(this.hitTop, this.hitCount * 2);
                    this.hitX = Arrays.copyOf(this.hitX, this.hitCount * 2);
                    this.hitLine = Arrays.copyOf(this.hitLine, this.hitCount * 2);
                }
                this.hitTop[this.hitCount] = this.drawTop[i];
                this.hitX[this.hitCount] = this.textX;
                this.hitLine[this.hitCount] = m.lines.get(this.drawIndex[i]);
                ++this.hitCount;
            }
        }
    }

    private static float sq(float v) {
        return v * v;
    }

    private float edge(float top, float bottom, float viewTop, float viewBottom) {
        float out = Math.max(viewTop - top, bottom - viewBottom);
        return out <= 0.0f ? 1.0f : Easing.clamp01(1.0f - out / this.lineH);
    }

    private void add(Message m, int li, float top, float vis) {
        if (this.drawCount == this.drawMsg.length) {
            int c = this.drawCount * 2;
            this.drawMsg = Arrays.copyOf(this.drawMsg, c);
            this.drawIndex = Arrays.copyOf(this.drawIndex, c);
            this.drawTop = Arrays.copyOf(this.drawTop, c);
            this.drawVis = Arrays.copyOf(this.drawVis, c);
        }
        this.drawMsg[this.drawCount] = m;
        this.drawIndex[this.drawCount] = li;
        this.drawTop[this.drawCount] = top;
        this.drawVis[this.drawCount] = vis;
        ++this.drawCount;
    }

    private void drawLine(Style st, Message m, int li, float top, float alpha, int base, float slide) {
        if (alpha <= 0.02f) {
            return;
        }
        float ty = top + (this.lineH - 9.0f) / 2.0f + 1.0f;
        if (st.timestamps && li == 0 && m.stamp != null) {
            ChatRenderer.text(st, m.stamp, this.textX - this.stampW + slide, ty, ColorUtil.mulAlpha(base, alpha * 0.5f));
        }
        float e = Easing.outCubic(m.replace);
        if (m.oldLines != null && m.replace < 1.0f) {
            int oi = li - (m.lines.size() - m.oldLines.size());
            if (oi >= 0 && oi < m.oldLines.size()) {
                ChatRenderer.text(st, m.oldLines.get((int)oi).text, this.textX + slide, ty, ColorUtil.mulAlpha(base, alpha * (1.0f - e)), st.names);
            }
            ChatRenderer.text(st, m.lines.get((int)li).text, this.textX + slide, ty, ColorUtil.mulAlpha(base, alpha * e), st.names);
            return;
        }
        ChatRenderer.text(st, m.lines.get((int)li).text, this.textX + slide, ty, ColorUtil.mulAlpha(base, alpha), st.names);
    }

    private static void text(Style st, String s, float x, float y, int color) {
        ChatRenderer.text(st, s, x, y, color, null);
    }

    private static void text(Style st, String s, float x, float y, int color, NametagElement names) {
        boolean shadow;
        if (color >>> 24 < 6) {
            return;
        }
        boolean bl = shadow = st.shadow || st.background == 2;
        if (names != null) {
            NametagElement.drawLine(names, st.modFont, s, x, y, color, shadow);
            if (!st.modFont) {
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            }
            return;
        }
        if (st.modFont) {
            HudFont.draw(s, x, y, color, shadow);
        } else {
            ChatRenderer.font().func_175065_a(s, x, y, color, shadow);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        }
    }

    private void drawBubble(Style st, HudLook look, Message m, float lastLineTop, float alpha, float left, float r) {
        if (alpha <= 0.003f) {
            return;
        }
        float bw = m.widest + this.stampW + ChatRenderer.padX(st) * 2.0f;
        float bh = (float)m.lines.size() * this.lineH + 3.0f;
        float bottom = lastLineTop + this.lineH + 1.5f;
        float top = bottom - bh;
        float slide = -(1.0f - Easing.outCubic(m.appear)) * 10.0f;
        float br = Math.min(bh / 2.0f, Math.max(r, 3.0f));
        if (st.themed) {
            HudPanel.background(left + slide, top, bw, bh, br, look, alpha);
            HudPanel.foreground(left + slide, top, bw, bh, br, look, alpha);
        } else {
            Ui.roundRect(left + slide, top, bw, bh, br, ColorUtil.mulAlpha(Integer.MIN_VALUE, alpha));
        }
    }

    private void drawMention(Style st, Message m, float bottom, float alpha, float left, int accent) {
        float w;
        float h = (float)m.lines.size() * this.lineH;
        float top = bottom - h;
        float f = w = st.background == 1 ? m.widest + this.stampW + ChatRenderer.padX(st) * 2.0f : this.panelW;
        if (st.background == 1) {
            left -= (1.0f - Easing.outCubic(m.appear)) * 10.0f;
        }
        Ui.rect(left, top, w, h, ColorUtil.mulAlpha(accent | 0xFF000000, 0.16f * alpha));
        float bar = Math.max(1.0f, (float)Math.round(1.5f * Ui.px)) / Ui.px;
        Ui.roundRect(left, top + 0.5f, bar, h - 1.0f, bar / 2.0f, ColorUtil.mulAlpha(accent | 0xFF000000, 0.95f * alpha));
    }

    private void drawCounter(Style st, Message m, float lastTop, float alpha, int accent) {
        ChatWrap.Line last = m.lines.get(m.lines.size() - 1);
        String label = "\u00d7" + m.count;
        float tw = ChatRenderer.width(st, label);
        float h = 8.0f;
        float w = tw + 5.0f;
        float x = this.textX + last.width + 2.0f;
        float y = lastTop + (this.lineH - h) / 2.0f + 0.5f;
        float p = Easing.outBack(m.pop, 2.2f);
        float s = m.pop >= 1.0f ? 1.0f : 1.0f + 0.45f * (1.0f - p);
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)(x + w / 2.0f), (float)(y + h / 2.0f), (float)0.0f);
        GlStateManager.func_179152_a((float)s, (float)s, (float)1.0f);
        GlStateManager.func_179109_b((float)(-(x + w / 2.0f)), (float)(-(y + h / 2.0f)), (float)0.0f);
        Ui.roundRect(x, y, w, h, h / 2.0f, ColorUtil.mulAlpha(accent | 0xFF000000, 0.28f * alpha));
        ChatRenderer.text(st, "\u00a7r" + label, x + 2.5f, y - 0.5f, ColorUtil.mulAlpha(ColorUtil.lerp(accent | 0xFF000000, -1, 0.55f), alpha));
        GlStateManager.func_179121_F();
    }

    private void drawScrollbar(Style st, HudLook look, Frame f, int accent, float dt, float speed) {
        boolean want;
        float max = this.contentH - this.viewOpen;
        boolean bl = want = this.openT > 0.01f && max > 0.5f;
        this.barShownT = speed <= 0.0f ? (want ? 1.0f : 0.0f) : Easing.approach(this.barShownT, want ? 1.0f : 0.0f, 14.0f * speed, dt);
        boolean bl2 = this.barShown = this.barShownT > 0.02f && max > 0.5f;
        if (!this.barShown) {
            return;
        }
        float a = this.barShownT * this.openT;
        float thumbH = Math.max(8.0f, this.viewOpen * this.viewOpen / this.contentH);
        float t = Easing.clamp01(this.scroll.value / max);
        this.trackY = -this.viewOpen;
        this.trackH = this.viewOpen;
        this.barH = thumbH;
        this.barY = -thumbH - (this.viewOpen - thumbH) * t;
        if (st.themedScrollbar && st.themed) {
            float w = this.barHover || this.barDrag ? 3.0f : 2.0f;
            this.barW = 3.0f;
            this.barX = this.panelX + this.panelW - 4.0f;
            int text = look.colors.text | 0xFF000000;
            Ui.roundRect(this.barX + (3.0f - w) / 2.0f, this.trackY, w, this.trackH, w / 2.0f, ColorUtil.mulAlpha(text, 0.07f * a));
            int c = this.barHover || this.barDrag ? ColorUtil.lerp(text, accent | 0xFF000000, 0.6f) : text;
            Ui.roundRect(this.barX + (3.0f - w) / 2.0f, this.barY, w, this.barH, w / 2.0f, ColorUtil.mulAlpha(c, (this.barHover || this.barDrag ? 0.85f : 0.45f) * a));
        } else {
            this.barX = this.panelX - 3.0f;
            this.barW = 2.0f;
            int strength = this.scroll.value > 0.5f ? 170 : 96;
            int color = this.unseen > 0 ? 0xCC3333 : 0x3333AA;
            Ui.rect(this.barX, this.barY, 2.0f, this.barH, ColorUtil.mulAlpha(strength << 24 | color, a));
            Ui.rect(this.barX + 1.0f, this.barY, 1.0f, this.barH, ColorUtil.mulAlpha(strength << 24 | 0xCCCCCC, a));
        }
    }

    private void drawPill(Style st, HudLook look, Frame f, int accent, float dt, float speed) {
        boolean want;
        boolean bl = want = st.newPill && f.open && this.unseen > 0 && this.scrollTarget > 0.5f;
        float f2 = speed <= 0.0f ? (want ? 1.0f : 0.0f) : (this.pillShown = Easing.approach(this.pillShown, want ? 1.0f : 0.0f, 16.0f * speed, dt));
        if (this.pillShown <= 0.02f) {
            this.pillW = 0.0f;
            return;
        }
        String label = this.unseen == 1 ? "1 new message" : this.unseen + " new messages";
        float tw = ChatRenderer.width(st, label);
        this.pillH = 10.0f;
        this.pillW = tw + 16.0f;
        this.pillX = this.panelX + (this.panelW - this.pillW) / 2.0f;
        float e = Easing.outCubic(this.pillShown);
        this.pillY = -this.pillH - 3.0f + (1.0f - e) * 4.0f;
        Ui.shadow(this.pillX, this.pillY + 1.0f, this.pillW, this.pillH, this.pillH / 2.0f, 4.0f, ColorUtil.mulAlpha(0x66000000, e));
        Ui.roundRect(this.pillX, this.pillY, this.pillW, this.pillH, this.pillH / 2.0f, ColorUtil.mulAlpha(accent | 0xFF000000, 0.92f * e));
        float ax = this.pillX + 6.5f;
        float ay = this.pillY + this.pillH / 2.0f;
        float lw = Math.max(1.0f, (float)Math.round(0.9f * Ui.px)) / Ui.px;
        Ui.line(ax, ay - 2.4f, ax, ay + 2.0f, lw, true, ColorUtil.mulAlpha(-1, e));
        Ui.line(ax - 1.9f, ay + 0.3f, ax, ay + 2.2f, lw, true, ColorUtil.mulAlpha(-1, e));
        Ui.line(ax + 1.9f, ay + 0.3f, ax, ay + 2.2f, lw, true, ColorUtil.mulAlpha(-1, e));
        Style plain = st;
        ChatRenderer.text(plain, "\u00a7r" + label, this.pillX + 11.0f, this.pillY + 1.0f, ColorUtil.mulAlpha(-1, e));
    }

    IChatComponent partAt(float x, float y) {
        if (this.pillW > 0.0f && this.pillShown > 0.5f && x >= this.pillX && x < this.pillX + this.pillW && y >= this.pillY && y < this.pillY + this.pillH) {
            return null;
        }
        for (int i = 0; i < this.hitCount; ++i) {
            if (!(y >= this.hitTop[i]) || !(y < this.hitTop[i] + this.lineH)) continue;
            float lx = x - this.hitX[i];
            return lx < 0.0f ? null : this.hitLine[i].partAt(lx);
        }
        return null;
    }

    float[] findForTest(String clickValue) {
        for (int i = 0; i < this.hitCount; ++i) {
            ChatWrap.Line l = this.hitLine[i];
            for (int p = 0; p < l.parts.length; ++p) {
                ClickEvent c = l.parts[p].func_150256_b().func_150235_h();
                if (c == null || !clickValue.equals(c.func_150668_b())) continue;
                return new float[]{this.hitX[i] + (l.x0[p] + l.x1[p]) / 2.0f, this.hitTop[i] + this.lineH / 2.0f};
            }
        }
        return null;
    }

    boolean overPill(float x, float y) {
        return this.pillW > 0.0f && this.pillShown > 0.5f && x >= this.pillX && x < this.pillX + this.pillW && y >= this.pillY && y < this.pillY + this.pillH;
    }

    int overBar(float x, float y) {
        if (!(this.barShown && this.barX - 2.0f <= x && x < this.barX + this.barW + 2.0f)) {
            return 0;
        }
        if (y >= this.barY && y < this.barY + this.barH) {
            return 1;
        }
        return y >= this.trackY && y < this.trackY + this.trackH ? 2 : 0;
    }

    void barState(boolean hover, boolean drag) {
        this.barHover = hover;
        this.barDrag = drag;
    }

    float fractionForThumbTop(float thumbTop) {
        float room = this.viewOpen - this.barH;
        if (room <= 0.0f) {
            return 0.0f;
        }
        return Easing.clamp01((-this.barH - thumbTop) / room);
    }

    float openAmount() {
        return this.openT;
    }

    int messageCount() {
        return this.messages.size();
    }

    int unseen() {
        return this.unseen;
    }

    float scrollValue() {
        return this.scroll.value;
    }

    String describeForTest() {
        int stacked = 0;
        int maxCount = 0;
        int mentions = 0;
        int lines = 0;
        for (Message m : this.messages) {
            if (m.count > 1) {
                ++stacked;
                maxCount = Math.max(maxCount, m.count);
            }
            if (m.mention) {
                ++mentions;
            }
            lines += m.lines == null ? 0 : m.lines.size();
        }
        return this.messages.size() + " messages in " + lines + " lines, " + stacked + " stacked (most \u00d7" + maxCount + "), " + mentions + " mentions, " + this.drawCount + " lines drawn, " + this.hitCount + " clickable, scroll " + String.format("%.1f/%.1f", Float.valueOf(this.scroll.value), Float.valueOf(this.scrollTarget)) + ", unseen " + this.unseen + ", open " + String.format("%.2f", Float.valueOf(this.openT));
    }

    private static final class Message {
        final List<ChatLine> sources = new ArrayList<ChatLine>(2);
        final IChatComponent component;
        final int id;
        int counter;
        long time;
        String key;
        int count = 1;
        boolean mention;
        String stamp;
        List<ChatWrap.Line> lines;
        int layoutVersion = -1;
        int fittedCount;
        float height;
        float widest;
        final Spring y = new Spring();
        float appear = 1.0f;
        float pop = 1.0f;
        List<ChatWrap.Line> oldLines;
        float replace = 1.0f;
        boolean seen;

        Message(ChatLine source) {
            this.sources.add(source);
            this.component = source.func_151461_a();
            this.id = source.func_74539_c();
            this.counter = source.func_74540_b();
        }

        String key() {
            if (this.key == null) {
                this.key = this.component.func_150254_d();
            }
            return this.key;
        }
    }

    static final class Frame {
        float left = 2.0f;
        float bottom;
        float scale = 1.0f;
        float chatWidth = 320.0f;
        float heightOpen = 180.0f;
        float heightClosed = 90.0f;
        boolean open;
        float ticks;
        float opacity = 1.0f;
        boolean colors = true;
        float row;
        float rowFull;
        float rowIn;

        Frame() {
        }
    }

    static final class Style {
        boolean themed = true;
        boolean modFont = true;
        boolean shadow = true;
        boolean themedScrollbar = true;
        int background = 0;
        float spacing = 1.0f;
        float bgOpacity = 1.0f;
        boolean timestamps;
        boolean twelveHour;
        boolean stack;
        boolean mentions;
        boolean newPill;
        String myName = "";
        NametagElement names;

        Style() {
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.discord.DiscordClient;
import com.furiah.visuals.module.watermark.discord.DiscordState;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.Arrays;

final class DiscordItem
extends IslandItem {
    static final int ACT_VIEW = 1;
    static final int ACT_MUTE = 2;
    static final int ACT_DEAF = 3;
    static final int ACT_LEAVE = 4;
    static final int ACT_INFO = 5;
    static final long CONFIRM_MS = 1500L;
    private static final float MAX_CHANNEL = 110.0f;
    private float ring;
    private float time;
    private long leaveArmedUntil;
    private float armed;
    private String statusText = "";
    private String countText = "";
    private float statusW;
    private float countW;
    private float leaveW;
    private int measuredPx;
    private float logoEnd;
    private float statusEnd;
    private float buttonsStart;
    private float contentW;
    private final int[] buttons = new int[3];
    private final float[] buttonX = new float[3];
    private int buttonCount;
    float testLogoX;
    float testCy;
    final float[] testButtonX = new float[3];

    DiscordItem(WaterMarkModule wm) {
        super(wm, "discord", "Discord", "Your Discord voice channel (who is in it, mute, deafen, leave) and your DMs as notifications.", IslandIcons.Icon.DISCORD);
        this.shared(wm.discordStatus);
        this.shared(wm.discordOnline);
        this.shared(wm.discordRing);
        this.shared(wm.discordMuteButton);
        this.shared(wm.discordDeafenButton);
        this.shared(wm.discordLeaveButton);
    }

    private DiscordState state() {
        return this.wm.discord().state();
    }

    @Override
    String panelValue() {
        DiscordState st = this.state();
        if (st.inVoice()) {
            return "In a call \u00b7 " + st.members.size();
        }
        return st.connected() ? "Connected" : "Not connected";
    }

    @Override
    String panelDescription() {
        return "Calls and DMs";
    }

    @Override
    String panelSetup() {
        return this.wm.discord().secrets().hasApp() ? null : "Set up \u203a";
    }

    private DiscordClient client() {
        return this.wm.discord();
    }

    static float logoSize(IslandStyle s) {
        return s.icon * 1.22f;
    }

    private static float buttonSize(IslandStyle s) {
        return s.icon * 0.9f;
    }

    private static float buttonStep(IslandStyle s) {
        return DiscordItem.buttonSize(s) + s.gap * 1.5f;
    }

    static int logoColor(IslandStyle s, boolean connected) {
        int c = s.light ? -10983950 : -1;
        return connected ? c : ColorUtil.withAlpha(c, 0.36f);
    }

    boolean leaveArmed() {
        return System.currentTimeMillis() < this.leaveArmedUntil;
    }

    @Override
    void frame(float dt, IslandDraw d, IslandStyle s) {
        this.time += dt;
        DiscordState st = this.state();
        this.ring = Easing.approach(this.ring, st.speaking && this.wm.discordRing.get() ? 1.0f : 0.0f, st.speaking ? 14.0f : 6.0f, dt);
        this.armed = Easing.approach(this.armed, this.leaveArmed() ? 1.0f : 0.0f, 16.0f, dt);
    }

    private void measureText(IslandDraw d, IslandStyle s, DiscordState st) {
        String status = "";
        String count = "";
        if (st.inVoice() && this.wm.discordStatus.get()) {
            status = st.channelName == null ? "" : st.channelName;
            count = " \u00b7 " + st.members.size();
        } else if (st.connected() && this.wm.discordOnline.get()) {
            status = "Online";
        }
        int px = d.pixels(s.font);
        if (px != this.measuredPx || !status.equals(this.statusText) || !count.equals(this.countText)) {
            this.measuredPx = px;
            this.statusText = status;
            this.countText = count;
            this.statusW = status.isEmpty() ? 0.0f : Math.min(110.0f, d.width(false, s.font, status));
            this.countW = count.isEmpty() ? 0.0f : d.width(false, s.font, count);
            this.leaveW = d.width(true, s.small, "Leave?");
        }
    }

    private int layoutButtons(DiscordState st) {
        int n = 0;
        if (st.connected()) {
            if (this.wm.discordMuteButton.get()) {
                this.buttons[n++] = 2;
            }
            if (this.wm.discordDeafenButton.get()) {
                this.buttons[n++] = 3;
            }
            if (this.wm.discordLeaveButton.get() && st.inVoice()) {
                this.buttons[n++] = 4;
            }
        }
        this.buttonCount = n;
        return n;
    }

    private boolean showMutedIcon(DiscordState st) {
        return st.connected() && st.mute && !st.deaf && !this.wm.discordMuteButton.get();
    }

    private boolean showDeafIcon(DiscordState st) {
        return st.connected() && st.deaf && !this.wm.discordDeafenButton.get();
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        int n;
        DiscordState st = this.state();
        this.measureText(d, s, st);
        float w = DiscordItem.logoSize(s);
        if (!this.statusText.isEmpty()) {
            w += s.gap * 1.2f + DiscordItem.dotSize(s) + s.gap * 0.8f + this.statusW + this.countW;
        }
        if (this.showMutedIcon(st)) {
            w += s.gap + s.icon * 0.9f;
        }
        if (this.showDeafIcon(st)) {
            w += s.gap + s.icon * 0.9f;
        }
        if ((n = this.layoutButtons(st)) > 0) {
            w += s.gap * 1.8f + DiscordItem.buttonStep(s) * (float)n - s.gap * 1.5f;
            w += (this.leaveW + s.gap * 1.6f) * this.armed;
        }
        return w;
    }

    private static float dotSize(IslandStyle s) {
        return 6.0f * s.font / 13.0f;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        DiscordState st = this.state();
        this.measureText(d, s, st);
        float start = x;
        boolean connected = st.connected();
        float ls = DiscordItem.logoSize(s);
        float lcx = x + ls / 2.0f;
        if (this.ring > 0.01f) {
            float pulse = 0.5f + 0.5f * (float)Math.sin((double)this.time * 7.0);
            float r = ls * 0.58f + 1.2f * pulse;
            d.glow(lcx, cy, ls * 2.4f, ColorUtil.withAlpha(-12723068, 0.28f * this.ring));
            d.outline(lcx - r, cy - r, r * 2.0f, r * 2.0f, r, 1.4f, ColorUtil.withAlpha(-12723068, (0.55f + 0.35f * pulse) * this.ring));
        }
        d.icon(IslandIcons.Icon.DISCORD, x, cy - ls / 2.0f, ls, DiscordItem.logoColor(s, connected));
        this.testLogoX = lcx;
        this.testCy = cy;
        this.logoEnd = (x += ls) - start;
        if (!this.statusText.isEmpty()) {
            float dot = DiscordItem.dotSize(s);
            int dotColor = st.inVoice() ? (st.voiceUp() ? -12723068 : -15811) : -12723068;
            d.glow((x += s.gap * 1.2f) + dot / 2.0f, cy, dot * 3.2f, ColorUtil.withAlpha(dotColor, 0.35f));
            d.circle(x + dot / 2.0f, cy, dot / 2.0f, dotColor);
            x += dot + s.gap * 0.8f;
            float full = d.width(false, s.font, this.statusText);
            if (full > this.statusW + 0.5f) {
                d.pushWindow(x, x + this.statusW, 6.0f);
                d.textMiddle(false, s.font, this.statusText, x, cy, s.text);
                d.popWindow();
            } else {
                d.textMiddle(false, s.font, this.statusText, x, cy, s.text);
            }
            x += this.statusW;
            if (this.countW > 0.0f) {
                d.textMiddle(false, s.font, this.countText, x, cy, s.muted);
                x += this.countW;
            }
        }
        this.statusEnd = x - start;
        float si = s.icon * 0.9f;
        if (this.showMutedIcon(st)) {
            d.icon(IslandIcons.Icon.MIC_OFF, x += s.gap, cy - si / 2.0f, si, -43674);
            x += si;
        }
        if (this.showDeafIcon(st)) {
            d.icon(IslandIcons.Icon.HEADSET_OFF, x += s.gap, cy - si / 2.0f, si, -43674);
            x += si;
        }
        this.buttonsStart = x - start;
        Arrays.fill(this.testButtonX, Float.NaN);
        int n = this.buttonCount;
        if (n > 0) {
            this.buttonsStart = (x += s.gap * 1.8f) - start;
            float bs = DiscordItem.buttonSize(s);
            for (int i = 0; i < n; ++i) {
                this.buttonX[i] = x - start;
                this.testButtonX[this.buttons[i] - 2] = x + bs / 2.0f;
                x = this.drawButton(d, s, st, this.buttons[i], x, cy, bs);
                if (i + 1 >= n) continue;
                x += s.gap * 1.5f;
            }
        }
        this.contentW = x - start;
    }

    private float drawButton(IslandDraw d, IslandStyle s, DiscordState st, int action, float x, float cy, float bs) {
        switch (action) {
            case 2: {
                boolean on = st.mute || st.deaf;
                d.icon(on ? IslandIcons.Icon.MIC_OFF : IslandIcons.Icon.MIC, x, cy - bs / 2.0f, bs, on ? -43674 : s.text);
                return x + bs;
            }
            case 3: {
                boolean on = st.deaf;
                d.icon(on ? IslandIcons.Icon.HEADSET_OFF : IslandIcons.Icon.HEADSET, x, cy - bs / 2.0f, bs, on ? -43674 : s.text);
                return x + bs;
            }
        }
        float extra = (this.leaveW + s.gap * 1.6f) * this.armed;
        if (this.armed > 0.01f) {
            float ph = s.height * 0.68f;
            d.roundRect(x - s.gap * 0.6f, cy - ph / 2.0f, bs + extra + s.gap * 1.2f, ph, ph / 2.0f, ColorUtil.withAlpha(-43674, 0.22f * this.armed));
        }
        d.icon(IslandIcons.Icon.HANGUP, x, cy - bs / 2.0f, bs, -43674);
        if (this.armed > 0.01f) {
            d.pushWindow(x + bs, x + bs + extra, 2.0f);
            d.textMiddle(true, s.small, "Leave?", x + bs + s.gap * 0.8f, cy, ColorUtil.mulAlpha(-43674, this.armed));
            d.popWindow();
        }
        return x + bs + extra;
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        DiscordState st = this.state();
        float lx = mx - x;
        float top = cy - s.height / 2.0f;
        if (lx < this.logoEnd + s.gap * 0.6f) {
            boolean open = st.connected();
            hit.set(this, x - s.pad * 0.6f, top + 2.0f, this.logoEnd + s.pad * 0.6f + s.gap * 0.6f, s.height - 4.0f, open ? 1 : 5, DiscordItem.logoTooltip(st), open);
            return true;
        }
        if (this.buttonCount > 0 && lx >= this.buttonsStart - s.gap * 0.75f) {
            float bs = DiscordItem.buttonSize(s);
            for (int i = 0; i < this.buttonCount; ++i) {
                float bx = this.buttonX[i];
                float bw = bs + (this.buttons[i] == 4 ? (this.leaveW + s.gap * 1.6f) * this.armed : 0.0f);
                if (!(lx >= bx - s.gap * 0.75f) || !(lx < bx + bw + s.gap * 0.75f)) continue;
                hit.set(this, x + bx - 3.0f, cy - bs / 2.0f - 3.0f, bw + 6.0f, bs + 6.0f, this.buttons[i], this.buttonTooltip(st, this.buttons[i]), true);
                return true;
            }
        }
        if (lx <= this.statusEnd && st.inVoice()) {
            hit.set(this, x + this.logoEnd, top + 2.0f, this.statusEnd - this.logoEnd, s.height - 4.0f, 5, DiscordItem.channelTooltip(st), false);
            return true;
        }
        hit.set(this, x - s.pad, top, this.contentW + s.pad * 2.0f, s.height, 5, DiscordItem.logoTooltip(st), false);
        return true;
    }

    static String logoTooltip(DiscordState st) {
        switch (st.status) {
            case CONNECTED: {
                return "Discord: " + (st.userName.isEmpty() ? "connected" : st.userName) + "  (click: your voice channel)";
            }
            case NOT_RUNNING: {
                return "Discord isn't running";
            }
            case NOT_SET_UP: {
                return "Discord: not set up yet (menu: WaterMark, Discord)";
            }
            case NEEDS_CONNECT: {
                return "Discord: press Connect in the menu (WaterMark, Discord)";
            }
            case WAITING_APPROVAL: {
                return "Discord: approve Furiah's Visuals in the Discord app";
            }
            case CONNECTING: {
                return st.message.isEmpty() ? "Discord: connecting\u2026" : "Discord: " + st.message;
            }
            case FAILED: 
            case UNSUPPORTED: {
                return "Discord: " + st.message;
            }
        }
        return "Discord";
    }

    static String channelTooltip(DiscordState st) {
        int n = st.members.size();
        return (st.channelName == null ? "Voice" : st.channelName) + (st.guildName.isEmpty() ? "" : " in " + st.guildName) + "  \u00b7  " + n + (n == 1 ? " person" : " people") + (st.voiceUp() ? "" : "  \u00b7  connecting\u2026");
    }

    String buttonTooltip(DiscordState st, int action) {
        switch (action) {
            case 2: {
                return st.deaf ? "Undeafen to unmute" : (st.mute ? "Unmute" : "Mute");
            }
            case 3: {
                return st.deaf ? "Undeafen" : "Deafen";
            }
        }
        return this.leaveArmed() ? "Click again to leave " + (st.channelName == null ? "the call" : st.channelName) : "Disconnect (click twice)";
    }

    @Override
    void click(IslandItem.Hit hit, float mx, float my) {
        this.act(hit.action);
    }

    void act(int action) {
        DiscordState st = this.state();
        switch (action) {
            case 1: {
                if (!st.connected()) break;
                this.wm.toggleDiscordView();
                break;
            }
            case 2: {
                if (st.deaf) {
                    this.client().setDeaf(false);
                    this.wm.islandToggle(true);
                    break;
                }
                this.client().setMute(!st.mute);
                this.wm.islandToggle(st.mute);
                break;
            }
            case 3: {
                this.client().setDeaf(!st.deaf);
                this.wm.islandToggle(st.deaf);
                break;
            }
            case 4: {
                if (this.leaveArmed()) {
                    this.leaveArmedUntil = 0L;
                    this.client().leaveVoice();
                    this.wm.islandClick();
                    break;
                }
                this.leaveArmedUntil = System.currentTimeMillis() + 1500L;
                this.wm.islandConfirm();
                break;
            }
        }
    }
}


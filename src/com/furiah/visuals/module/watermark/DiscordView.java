/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.DiscordAvatars;
import com.furiah.visuals.module.watermark.DiscordItem;
import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.discord.DiscordState;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.List;

final class DiscordView {
    static final int ACT_MUTE = 500;
    static final int ACT_DEAF = 501;
    static final int ACT_LEAVE = 502;
    static final int ACT_CLOSE = 503;
    static final int ACT_INFO = 504;
    private static final int MAX_AVATARS = 5;
    private static final float MAX_NAME = 150.0f;
    private final WaterMarkModule wm;
    private final DiscordAvatars avatars = new DiscordAvatars();
    private final float[] speakGlow = new float[5];
    private float time;
    private String nameText = "";
    private String guildText = "";
    private String moreText = "";
    private float nameW;
    private float guildW;
    private float moreW;
    private float leaveW;
    private int measuredPx;
    private float labelEnd;
    private float avatarsStart;
    private float avatarsEnd;
    private float buttonsStart;
    private float buttonsEnd;
    private float logoStart;
    private float width;
    private final float[] avatarX = new float[6];
    private int avatarCount;
    private final int[] buttons = new int[3];
    private final float[] buttonX = new float[3];
    private int buttonCount;

    DiscordView(WaterMarkModule wm) {
        this.wm = wm;
    }

    DiscordAvatars avatars() {
        return this.avatars;
    }

    private DiscordState state() {
        return this.wm.discord().state();
    }

    private static float avatarSize(IslandStyle s) {
        return Math.round(s.height * 0.66f);
    }

    private static float buttonSize(IslandStyle s) {
        return s.icon * 0.95f;
    }

    private void measureText(IslandDraw d, IslandStyle s, DiscordState st) {
        String name = st.inVoice() ? (st.channelName == null ? "Voice" : st.channelName) : "Not in a voice channel";
        String guild = st.inVoice() && !st.guildName.isEmpty() ? st.guildName : "";
        int extra = Math.max(0, st.members.size() - 5);
        String more = extra > 0 ? "+" + extra : "";
        int px = d.pixels(s.font);
        if (!(px == this.measuredPx && name.equals(this.nameText) && guild.equals(this.guildText) && more.equals(this.moreText))) {
            this.measuredPx = px;
            this.nameText = name;
            this.guildText = guild;
            this.moreText = more;
            this.nameW = Math.min(150.0f, d.width(st.inVoice(), s.font, name));
            this.guildW = guild.isEmpty() ? 0.0f : Math.min(150.0f, d.width(false, s.small, guild));
            this.moreW = more.isEmpty() ? 0.0f : d.width(true, s.small, more);
            this.leaveW = d.width(true, s.small, "Leave?");
        }
    }

    private int layoutButtons(DiscordState st) {
        int n = 0;
        this.buttons[n++] = 500;
        this.buttons[n++] = 501;
        if (st.inVoice()) {
            this.buttons[n++] = 502;
        }
        this.buttonCount = n;
        return n;
    }

    float measure(IslandDraw d, IslandStyle s) {
        DiscordState st = this.state();
        this.measureText(d, s, st);
        float w = s.pad + this.nameW;
        if (this.guildW > 0.0f) {
            w += s.gap + this.guildW;
        }
        w += s.pad;
        int shown = Math.min(5, st.members.size());
        if (st.inVoice() && shown > 0) {
            float as = DiscordView.avatarSize(s);
            w += s.pad * 0.8f + (float)shown * as + (float)(shown - 1) * s.gap * 0.7f;
            if (this.moreW > 0.0f) {
                w += s.gap * 0.9f + this.moreW + s.gap * 1.2f;
            }
            w += s.pad * 0.8f;
        }
        int n = this.layoutButtons(st);
        float armed = this.wm.discordItem.leaveArmed() ? 1.0f : 0.0f;
        w += s.pad * 0.8f + (float)n * DiscordView.buttonSize(s) + (float)(n - 1) * s.gap * 1.6f + (this.leaveW + s.gap * 1.6f) * armed + s.pad * 0.8f;
        return w += s.pad * 0.8f + DiscordItem.logoSize(s) + s.pad * 0.8f;
    }

    void draw(IslandDraw d, IslandStyle s, float x, float cy, float dt) {
        int i;
        int shown;
        this.time += dt;
        DiscordState st = this.state();
        this.measureText(d, s, st);
        float start = x;
        DiscordView.drawClipped(d, st.inVoice(), s.font, this.nameText, x += s.pad, cy, this.nameW, st.inVoice() ? s.text : s.muted);
        x += this.nameW;
        if (this.guildW > 0.0f) {
            DiscordView.drawClipped(d, false, s.small, this.guildText, x += s.gap, cy, this.guildW, s.muted);
            x += this.guildW;
        }
        this.labelEnd = (x += s.pad) - start;
        d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.avatarsStart = this.avatarsEnd = x - start;
        List<DiscordState.Member> members = st.members;
        this.avatarCount = shown = st.inVoice() ? Math.min(5, members.size()) : 0;
        if (shown > 0) {
            float as = DiscordView.avatarSize(s);
            x += s.pad * 0.8f;
            for (i = 0; i < shown; ++i) {
                DiscordState.Member m = members.get(i);
                this.avatarX[i] = x - start;
                this.drawAvatar(d, s, m, i, x, cy, as, dt);
                x += as + (i + 1 < shown ? s.gap * 0.7f : 0.0f);
            }
            if (this.moreW > 0.0f) {
                this.avatarX[shown] = (x += s.gap * 0.9f) - start;
                float ph = as * 0.8f;
                d.roundRect(x - s.gap * 0.6f, cy - ph / 2.0f, this.moreW + s.gap * 1.2f, ph, ph / 2.0f, ColorUtil.withAlpha(s.text, 0.12f));
                d.textMiddle(true, s.small, this.moreText, x, cy, s.dim);
                x += this.moreW + s.gap * 1.2f;
            }
            this.avatarsEnd = (x += s.pad * 0.8f) - start;
            d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        }
        this.buttonsStart = (x += s.pad * 0.8f) - start;
        float bs = DiscordView.buttonSize(s);
        for (i = 0; i < this.buttonCount; ++i) {
            this.buttonX[i] = x - start;
            x = this.drawButton(d, s, st, this.buttons[i], x, cy, bs);
            if (i + 1 >= this.buttonCount) continue;
            x += s.gap * 1.6f;
        }
        this.buttonsEnd = (x += s.pad * 0.8f) - start;
        d.hairline(x, cy - s.height * 0.25f, s.height * 0.5f, s.separator);
        this.logoStart = (x += s.pad * 0.8f) - start;
        float ls = DiscordItem.logoSize(s);
        int logo = DiscordItem.logoColor(s, true);
        d.glow(x + ls / 2.0f, cy, ls * 2.6f, ColorUtil.withAlpha(-10983950, s.light ? 0.25f : 0.45f));
        d.icon(IslandIcons.Icon.DISCORD, x, cy - ls / 2.0f, ls, logo);
        this.width = (x += ls + s.pad * 0.8f) - start;
    }

    private static void drawClipped(IslandDraw d, boolean bold, float size, String text, float x, float cy, float maxW, int color) {
        if (d.width(bold, size, text) > maxW + 0.5f) {
            d.pushWindow(x, x + maxW, 6.0f);
            d.textMiddle(bold, size, text, x, cy, color);
            d.popWindow();
        } else {
            d.textMiddle(bold, size, text, x, cy, color);
        }
    }

    private void drawAvatar(IslandDraw d, IslandStyle s, DiscordState.Member m, int i, float x, float cy, float as, float dt) {
        float r = as / 2.0f;
        float cx = x + r;
        this.speakGlow[i] = Easing.approach(this.speakGlow[i], m.speaking ? 1.0f : 0.0f, m.speaking ? 16.0f : 6.0f, dt);
        int texture = this.avatars.texture(m.id, m.avatar);
        if (texture > 0) {
            d.roundedImage(texture, x, cy - r, as, as, r, 0.0f, 0.0f, 1.0f, 1.0f, m.deaf ? -6645094 : -1);
        } else {
            int hue = ColorUtil.hsv((float)(m.id.hashCode() & 0xFFFF) / 65535.0f, 0.45f, s.light ? 0.75f : 0.6f);
            d.circle(cx, cy, r, hue);
            String initial = m.name.isEmpty() ? "?" : m.name.substring(0, 1).toUpperCase();
            d.textMiddle(true, s.small, initial, cx - d.width(true, s.small, initial) / 2.0f, cy, -1);
        }
        if (this.speakGlow[i] > 0.01f) {
            float pulse = 0.5f + 0.5f * (float)Math.sin((double)this.time * 7.0 + (double)i);
            float rr = r + 1.6f + 0.6f * pulse;
            d.outline(cx - rr, cy - rr, rr * 2.0f, rr * 2.0f, rr, 1.5f, ColorUtil.withAlpha(-12723068, (0.7f + 0.3f * pulse) * this.speakGlow[i]));
        }
        if (m.deaf || m.mute) {
            float br = as * 0.25f;
            float bx = x + as - br * 0.7f;
            float by = cy + r - br * 0.7f;
            d.circle(bx, by, br + 1.0f, s.light ? -1 : -15000284);
            d.circle(bx, by, br, -43674);
            float ic = br * 1.5f;
            d.icon(m.deaf ? IslandIcons.Icon.HEADSET_OFF : IslandIcons.Icon.MIC_OFF, bx - ic / 2.0f, by - ic / 2.0f, ic, -1);
        }
    }

    private float drawButton(IslandDraw d, IslandStyle s, DiscordState st, int action, float x, float cy, float bs) {
        float extra;
        boolean armed = this.wm.discordItem.leaveArmed();
        switch (action) {
            case 500: {
                boolean on = st.mute || st.deaf;
                d.icon(on ? IslandIcons.Icon.MIC_OFF : IslandIcons.Icon.MIC, x, cy - bs / 2.0f, bs, on ? -43674 : s.text);
                return x + bs;
            }
            case 501: {
                boolean on = st.deaf;
                d.icon(on ? IslandIcons.Icon.HEADSET_OFF : IslandIcons.Icon.HEADSET, x, cy - bs / 2.0f, bs, on ? -43674 : s.text);
                return x + bs;
            }
        }
        float f = extra = armed ? this.leaveW + s.gap * 1.6f : 0.0f;
        if (armed) {
            float ph = s.height * 0.68f;
            d.roundRect(x - s.gap * 0.6f, cy - ph / 2.0f, bs + extra + s.gap * 1.2f, ph, ph / 2.0f, ColorUtil.withAlpha(-43674, 0.22f));
        }
        d.icon(IslandIcons.Icon.HANGUP, x, cy - bs / 2.0f, bs, -43674);
        if (armed) {
            d.textMiddle(true, s.small, "Leave?", x + bs + s.gap * 0.8f, cy, -43674);
        }
        return x + bs + extra;
    }

    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        DiscordState st = this.state();
        float lx = mx - x;
        float top = cy - s.height / 2.0f;
        if (lx < 0.0f || lx > this.width) {
            return false;
        }
        if (lx < this.labelEnd) {
            hit.set(null, x, top + 2.0f, this.labelEnd, s.height - 4.0f, 504, st.inVoice() ? DiscordItem.channelTooltip(st) : "You are not in a voice channel", false);
            return true;
        }
        if (lx < this.avatarsEnd && this.avatarCount > 0) {
            float as = DiscordView.avatarSize(s);
            List<DiscordState.Member> members = st.members;
            for (int i = 0; i < this.avatarCount && i < members.size(); ++i) {
                if (!(lx >= this.avatarX[i] - s.gap * 0.35f) || !(lx < this.avatarX[i] + as + s.gap * 0.35f)) continue;
                DiscordState.Member m = members.get(i);
                hit.set(null, x + this.avatarX[i] - 2.0f, cy - as / 2.0f - 2.0f, as + 4.0f, as + 4.0f, 504, DiscordView.memberTooltip(m), false);
                return true;
            }
            if (this.moreW > 0.0f && lx >= this.avatarX[this.avatarCount] - s.gap) {
                StringBuilder b = new StringBuilder();
                for (int i = 5; i < members.size() && b.length() < 160; ++i) {
                    if (b.length() > 0) {
                        b.append(", ");
                    }
                    b.append(members.get((int)i).name);
                }
                hit.set(null, x + this.avatarX[this.avatarCount] - s.gap * 0.6f, cy - as * 0.4f, this.moreW + s.gap * 1.2f, as * 0.8f, 504, b.toString(), false);
                return true;
            }
            return false;
        }
        if (lx >= this.buttonsStart - s.gap && lx < this.buttonsEnd) {
            float bs = DiscordView.buttonSize(s);
            for (int i = 0; i < this.buttonCount; ++i) {
                boolean leave = this.buttons[i] == 502;
                float bw = bs + (leave && this.wm.discordItem.leaveArmed() ? this.leaveW + s.gap * 1.6f : 0.0f);
                if (!(lx >= this.buttonX[i] - s.gap * 0.8f) || !(lx < this.buttonX[i] + bw + s.gap * 0.8f)) continue;
                int itemAction = this.buttons[i] == 500 ? 2 : (this.buttons[i] == 501 ? 3 : 4);
                hit.set(null, x + this.buttonX[i] - 3.0f, cy - bs / 2.0f - 3.0f, bw + 6.0f, bs + 6.0f, this.buttons[i], this.wm.discordItem.buttonTooltip(st, itemAction), true);
                return true;
            }
            return false;
        }
        if (lx >= this.logoStart - s.pad * 0.4f) {
            float ls = DiscordItem.logoSize(s);
            hit.set(null, x + this.logoStart - s.pad * 0.5f, top + 2.0f, ls + s.pad, s.height - 4.0f, 503, "Back to the island", true);
            return true;
        }
        return false;
    }

    private static String memberTooltip(DiscordState.Member m) {
        String state = m.speaking ? "speaking" : (m.deaf ? "deafened" : (m.mute ? "muted" : ""));
        return m.name + (state.isEmpty() ? "" : "  \u00b7  " + state);
    }

    void click(int action) {
        switch (action) {
            case 500: {
                this.wm.discordItem.act(2);
                break;
            }
            case 501: {
                this.wm.discordItem.act(3);
                break;
            }
            case 502: {
                this.wm.discordItem.act(4);
                break;
            }
            case 503: {
                this.wm.closeDiscordView();
                break;
            }
        }
    }

    float buttonCenterForTest(int n, IslandStyle s) {
        if (n < 0) {
            return this.logoStart + DiscordItem.logoSize(s) / 2.0f;
        }
        return n < this.buttonCount ? this.buttonX[n] + DiscordView.buttonSize(s) / 2.0f : Float.NaN;
    }
}


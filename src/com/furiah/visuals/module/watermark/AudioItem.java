/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package com.furiah.visuals.module.watermark;

import com.furiah.visuals.module.watermark.IslandDraw;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.module.watermark.IslandItem;
import com.furiah.visuals.module.watermark.IslandStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.module.watermark.audio.AudioBridge;
import com.furiah.visuals.module.watermark.audio.MediaState;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class AudioItem
extends IslandItem {
    private static final int ACT_PREV = 1;
    private static final int ACT_TOGGLE = 2;
    private static final int ACT_NEXT = 3;
    private static final int ACT_SOURCE = 4;
    private static final int ACT_SEEK = 5;
    private static final int BARS = 5;
    private static final float MARQUEE_SPEED = 28.0f;
    private static final float MARQUEE_PAUSE = 1.2f;
    private final float[] levels = new float[17];
    private final float[] bars = new float[5];
    private float bass;
    private float time;
    private float marquee;
    private float marqueePhase;
    private int coverTexture;
    private String coverKey = "";
    private String titleText = "";
    private String artistText = "";
    private String appText = "";
    private float titleW;
    private float artistW;
    private float appW;
    private int measuredPx;
    private float lastX;
    private float coverEnd;
    private float visEnd;
    private float textStart;
    private float textEnd;
    private float badgeStart;
    private float badgeEnd;
    private float ctlStart;
    private float contentW;
    private static final int[] GROUP_FROM = new int[]{0, 2, 5, 8, 12};
    private static final int[] GROUP_TO = new int[]{2, 5, 8, 12, 16};

    AudioItem(WaterMarkModule wm) {
        super(wm, "audio", "Audio", "Whatever plays on your computer: title, cover, controls and a visualizer.", IslandIcons.Icon.NOTE);
        this.shared(wm.audioCover);
        this.shared(wm.audioVisualizer);
        this.shared(wm.audioTitle);
        this.shared(wm.audioArtist);
        this.shared(wm.audioSource);
        this.shared(wm.audioControls);
        this.shared(wm.audioProgress);
        this.shared(wm.audioMaxWidth);
        this.shared(wm.audioHideIdle);
    }

    private MediaState media() {
        return this.wm.audio().media();
    }

    @Override
    boolean available() {
        if (this.wm.audio().unavailable() != null) {
            return false;
        }
        MediaState m = this.media();
        return m.active || !this.wm.audioHideIdle.get();
    }

    @Override
    String panelValue() {
        MediaState m = this.media();
        if (!m.active || m.title == null || m.title.trim().isEmpty()) {
            return "Nothing playing";
        }
        String artist = m.artist == null ? "" : m.artist.trim();
        return m.title.trim() + (artist.isEmpty() ? "" : " \u2014 " + artist);
    }

    @Override
    String panelDescription() {
        return "What's playing";
    }

    @Override
    String panelSetup() {
        return this.wm.audio().unavailable() != null ? "Not available on this system" : null;
    }

    @Override
    void frame(float dt, IslandDraw d, IslandStyle s) {
        this.time += dt;
        AudioBridge.Cover c = this.wm.audio().takeCover();
        if (c != null) {
            this.upload(c);
        }
        MediaState m = this.media();
        boolean playing = m.isPlaying();
        boolean real = this.wm.realLevels() && this.wm.audio().levels(this.levels);
        for (int i = 0; i < 5; ++i) {
            float target;
            if (!playing) {
                target = 0.0f;
            } else if (real) {
                target = this.group(i);
            } else {
                float t = this.time * (1.7f + (float)i * 0.37f);
                target = 0.35f + 0.3f * (float)Math.sin(t + (float)i * 1.9f) + 0.2f * (float)Math.sin(t * 2.3f + (float)i);
                target = Math.max(0.08f, Math.min(1.0f, target));
            }
            float k = target > this.bars[i] ? 1.0f - (float)Math.exp(-dt / 0.03f) : 1.0f - (float)Math.exp(-dt / 0.28f);
            int n = i;
            this.bars[n] = this.bars[n] + (target - this.bars[i]) * k;
        }
        float bassTarget = playing ? (real ? this.levels[16] : 0.5f + 0.4f * (float)Math.sin(this.time * 5.2f)) : 0.0f;
        float kb = bassTarget > this.bass ? 1.0f - (float)Math.exp(-dt / 0.03f) : 1.0f - (float)Math.exp(-dt / 0.2f);
        this.bass += (bassTarget - this.bass) * kb;
        this.marqueePhase += dt;
    }

    private float group(int bar) {
        float max = 0.0f;
        for (int b = GROUP_FROM[bar]; b < GROUP_TO[bar]; ++b) {
            max = Math.max(max, this.levels[b]);
        }
        return Math.min(1.0f, max);
    }

    private void upload(AudioBridge.Cover c) {
        if (this.coverTexture > 0) {
            TextureUtil.func_147942_a((int)this.coverTexture);
        }
        int size = c.size;
        int levelsN = 1;
        while (size >> levelsN >= 8) {
            ++levelsN;
        }
        this.coverTexture = TextureUtil.func_110996_a();
        GlStateManager.func_179144_i((int)this.coverTexture);
        GL11.glTexParameteri((int)3553, (int)33085, (int)(levelsN - 1));
        GL11.glTexParameteri((int)3553, (int)10241, (int)9987);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)33071);
        GL11.glTexParameteri((int)3553, (int)10243, (int)33071);
        int[] level = c.argb;
        int w = size;
        for (int l = 0; l < levelsN; ++l) {
            IntBuffer buffer = BufferUtils.createIntBuffer((int)(w * w));
            buffer.put(level, 0, w * w).flip();
            GL11.glTexImage2D((int)3553, (int)l, (int)32856, (int)w, (int)w, (int)0, (int)32993, (int)33639, (IntBuffer)buffer);
            if (l + 1 >= levelsN) continue;
            level = AudioItem.halve(level, w);
            w /= 2;
        }
        this.coverKey = c.key;
    }

    private static int[] halve(int[] src, int w) {
        int nw = w / 2;
        int[] dst = new int[nw * nw];
        for (int y = 0; y < nw; ++y) {
            for (int x = 0; x < nw; ++x) {
                int i = y * 2 * w + x * 2;
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int k = 0; k < 4; ++k) {
                    int c = src[i + (k & 1) + (k >> 1) * w];
                    a += c >>> 24;
                    r += c >> 16 & 0xFF;
                    g += c >> 8 & 0xFF;
                    b += c & 0xFF;
                }
                dst[y * nw + x] = (a + 2) / 4 << 24 | (r + 2) / 4 << 16 | (g + 2) / 4 << 8 | (b + 2) / 4;
            }
        }
        return dst;
    }

    void release() {
        if (this.coverTexture > 0) {
            TextureUtil.func_147942_a((int)this.coverTexture);
            this.coverTexture = 0;
            this.coverKey = "";
        }
    }

    private float coverSize(IslandStyle s) {
        return Math.round(s.height * 0.72f);
    }

    private float visWidth(IslandStyle s) {
        return this.wm.visStyle.get() == WaterMarkModule.VisStyle.BARS ? s.icon * 1.45f : s.icon * 1.15f;
    }

    private float controlSize(IslandStyle s) {
        return s.icon * 0.82f;
    }

    private void measureText(IslandDraw d, IslandStyle s, MediaState m) {
        String app;
        int px = d.pixels(s.font);
        String title = m.active ? (m.title.isEmpty() ? "Unknown title" : m.title) : "Nothing playing";
        String artist = m.active && this.wm.audioArtist.get() && !m.artist.isEmpty() ? "  \u2014  " + m.artist : "";
        String string = app = m.active ? m.app : "";
        if (!(px == this.measuredPx && title.equals(this.titleText) && artist.equals(this.artistText) && app.equals(this.appText))) {
            this.measuredPx = px;
            if (!title.equals(this.titleText)) {
                this.marqueePhase = 0.0f;
            }
            this.titleText = title;
            this.artistText = artist;
            this.appText = app;
            this.titleW = d.width(true, s.font, title);
            this.artistW = artist.isEmpty() ? 0.0f : d.width(false, s.font, artist);
            this.appW = app.isEmpty() ? 0.0f : d.width(false, s.small, app);
        }
    }

    @Override
    float measure(IslandDraw d, IslandStyle s) {
        MediaState m = this.media();
        this.measureText(d, s, m);
        float w = 0.0f;
        if (!m.active) {
            return s.icon + s.gap + this.titleW;
        }
        if (this.wm.audioCover.get()) {
            w += this.coverSize(s) + s.gap * 1.4f;
        }
        if (this.wm.audioVisualizer.get()) {
            w += this.visWidth(s) + s.gap * 1.4f;
        }
        if (this.wm.audioTitle.get()) {
            w += Math.min(this.wm.audioMaxWidth.getFloat(), this.titleW + this.artistW);
        }
        if (this.wm.audioSource.get() && this.appW > 0.0f) {
            w += s.gap * 1.6f + s.icon * 0.8f + s.gap * 0.6f + this.appW;
        }
        if (this.wm.audioControls.get()) {
            w += s.gap * 1.8f + this.controlSize(s) * 3.0f + s.gap * 1.6f * 2.0f;
        }
        return w;
    }

    @Override
    void draw(IslandDraw d, IslandStyle s, float x, float cy) {
        boolean paused;
        MediaState m = this.media();
        this.measureText(d, s, m);
        this.lastX = x;
        if (!m.active) {
            d.icon(IslandIcons.Icon.NOTE, x, cy - s.icon / 2.0f, s.icon, s.accentAt(x + s.icon / 2.0f));
            d.textMiddle(false, s.font, this.titleText, x + s.icon + s.gap, cy, s.muted);
            this.contentW = 0.0f;
            this.ctlStart = 0.0f;
            this.badgeEnd = 0.0f;
            this.badgeStart = 0.0f;
            this.textEnd = 0.0f;
            this.textStart = 0.0f;
            this.visEnd = 0.0f;
            this.coverEnd = 0.0f;
            return;
        }
        float start = x;
        boolean bl = paused = !m.isPlaying();
        if (this.wm.audioCover.get()) {
            float size = this.coverSize(s);
            if (this.coverTexture > 0 && !m.thumbKey.isEmpty() && m.thumbKey.equals(this.coverKey)) {
                d.roundedImage(this.coverTexture, x, cy - size / 2.0f, size, size, size * 0.2f, 0.0f, 0.0f, 1.0f, 1.0f, paused ? -5197648 : -1);
            } else {
                int a = s.accentAt(x + size / 2.0f);
                d.roundRect(x, cy - size / 2.0f, size, size, size * 0.2f, a & 0xFFFFFF | 0x2E000000);
                float ic = size * 0.6f;
                d.icon(IslandIcons.Icon.NOTE, x + (size - ic) / 2.0f, cy - ic / 2.0f, ic, a);
            }
            x += size + s.gap * 1.4f;
        }
        this.coverEnd = x - start;
        if (this.wm.audioVisualizer.get()) {
            float vw = this.visWidth(s);
            if (this.wm.visStyle.get() == WaterMarkModule.VisStyle.BARS) {
                float bw = vw / 8.2f;
                float h = s.icon * 1.1f;
                for (int i = 0; i < 5; ++i) {
                    float bh = Math.max(bw, h * (0.12f + 0.88f * this.bars[i]));
                    float bx = x + (float)i * bw * 1.8f;
                    d.rect(bx, cy - bh / 2.0f, bw, bh, s.accentAt(bx + bw / 2.0f));
                }
            } else {
                float r = vw * 0.2f + vw * 0.16f * this.bass;
                int a = s.accentAt(x + vw / 2.0f);
                d.circle(x + vw / 2.0f, cy, vw * 0.2f, a);
                d.outline(x + vw / 2.0f - r - 2.0f, cy - r - 2.0f, (r + 2.0f) * 2.0f, (r + 2.0f) * 2.0f, r + 2.0f, 1.2f, a & 0xFFFFFF | (int)(255.0f * (0.25f + 0.6f * this.bass)) << 24);
            }
            x += vw + s.gap * 1.4f;
        }
        this.visEnd = x - start;
        this.textStart = x - start;
        if (this.wm.audioTitle.get()) {
            float maxW = this.wm.audioMaxWidth.getFloat();
            float full = this.titleW + this.artistW;
            float shown = Math.min(maxW, full);
            float offset = 0.0f;
            if (full > maxW) {
                float travel = full - maxW;
                float move = travel / 28.0f;
                float cycle = 2.0f * (1.2f + move);
                float t = this.marqueePhase % cycle;
                offset = t < 1.2f ? 0.0f : (t < 1.2f + move ? (t - 1.2f) / move * travel : (t < 2.4f + move ? travel : travel - (t - 2.4f - move) / move * travel));
                d.pushWindow(x, x + shown, 6.0f);
            }
            int titleColor = paused ? s.dim : s.text;
            d.textMiddle(true, s.font, this.titleText, x - offset, cy, titleColor);
            if (this.artistW > 0.0f) {
                d.textMiddle(false, s.font, this.artistText, x - offset + this.titleW, cy, s.muted);
            }
            if (full > maxW) {
                d.popWindow();
            }
            x += shown;
        }
        this.textEnd = x - start;
        this.badgeStart = this.badgeEnd = x - start;
        if (this.wm.audioSource.get() && this.appW > 0.0f) {
            this.badgeStart = (x += s.gap * 1.6f) - start;
            float ic = s.icon * 0.8f;
            d.icon(IslandIcons.Icon.APP, x, cy - ic / 2.0f, ic, s.dim);
            d.textMiddle(false, s.small, this.appText, x += ic + s.gap * 0.6f, cy, s.dim);
            this.badgeEnd = (x += this.appW) - start;
        }
        this.ctlStart = x - start;
        if (this.wm.audioControls.get()) {
            this.ctlStart = (x += s.gap * 1.8f) - start;
            float cs = this.controlSize(s);
            float step = cs + s.gap * 1.6f;
            d.icon(IslandIcons.Icon.PREV, x, cy - cs / 2.0f, cs, m.canPrevious ? s.text : s.muted);
            d.icon(m.isPlaying() ? IslandIcons.Icon.PAUSE : IslandIcons.Icon.PLAY, x + step, cy - cs / 2.0f, cs, (m.isPlaying() ? m.canPause : m.canPlay) ? s.text : s.muted);
            d.icon(IslandIcons.Icon.NEXT, x + step * 2.0f, cy - cs / 2.0f, cs, m.canNext ? s.text : s.muted);
            x += cs * 3.0f + s.gap * 1.6f * 2.0f;
        }
        this.contentW = x - start;
        if (this.wm.audioProgress.get() && m.durationMs > 0L) {
            float lineY = cy + s.height / 2.0f - 3.0f;
            float f = Math.max(0.0f, Math.min(1.0f, (float)m.positionNow() / (float)m.durationMs));
            d.rect(start, lineY, this.contentW, 1.5f, s.separator);
            d.rect(start, lineY, this.contentW * f, 1.5f, s.accentAt(start + this.contentW * f / 2.0f));
        }
    }

    @Override
    boolean hit(float mx, float my, float x, float cy, IslandStyle s, IslandItem.Hit hit) {
        MediaState m = this.media();
        float top = cy - s.height / 2.0f;
        if (!m.active) {
            hit.set(this, x - s.pad, top, s.icon + s.gap + this.titleW + s.pad * 2.0f, s.height, 0, "Nothing is playing", false);
            return true;
        }
        float lx = mx - x;
        if (this.wm.audioProgress.get() && m.durationMs > 0L && my >= cy + s.height / 2.0f - 7.0f && lx >= 0.0f && lx <= this.contentW) {
            hit.set(this, x, cy + s.height / 2.0f - 6.0f, this.contentW, 5.0f, 5, m.canSeek ? AudioItem.time(m.positionNow()) + " / " + AudioItem.time(m.durationMs) + "  (click to jump)" : AudioItem.time(m.positionNow()) + " / " + AudioItem.time(m.durationMs), m.canSeek);
            return true;
        }
        if (this.wm.audioControls.get() && lx >= this.ctlStart - s.gap) {
            boolean enabled;
            float cs = this.controlSize(s);
            float step = cs + s.gap * 1.6f;
            int i = (int)Math.floor((lx - this.ctlStart + s.gap * 0.8f) / step);
            i = Math.max(0, Math.min(2, i));
            float bx = x + this.ctlStart + (float)i * step;
            boolean bl = i == 0 ? m.canPrevious : (i == 1 ? (m.isPlaying() ? m.canPause : m.canPlay) : (enabled = m.canNext));
            String tip = i == 0 ? "Previous" : (i == 1 ? (m.isPlaying() ? "Pause" : "Play") : "Next");
            hit.set(this, bx - 3.0f, cy - cs / 2.0f - 3.0f, cs + 6.0f, cs + 6.0f, 1 + i, enabled ? tip : tip + " (not supported here)", enabled);
            return true;
        }
        if (this.wm.audioSource.get() && lx >= this.badgeStart && lx <= this.badgeEnd) {
            boolean several = m.sessions.size() > 1;
            hit.set(this, x + this.badgeStart - 3.0f, top + 3.0f, this.badgeEnd - this.badgeStart + 6.0f, s.height - 6.0f, 4, "Playing in " + m.app + (several ? "  (click to switch to another player)" : ""), several);
            return true;
        }
        hit.set(this, x - s.pad, top, this.contentW + s.pad * 2.0f, s.height, 0, m.title + (m.artist.isEmpty() ? "" : " \u2014 " + m.artist) + "  \u00b7  " + m.app, false);
        return true;
    }

    @Override
    void click(IslandItem.Hit hit, float mx, float my) {
        AudioBridge bridge = this.wm.audio();
        MediaState m = bridge.media();
        switch (hit.action) {
            case 1: {
                bridge.command("previous");
                break;
            }
            case 2: {
                bridge.command("toggle");
                bridge.assume(m.isPlaying() ? "paused" : "playing");
                break;
            }
            case 3: {
                bridge.command("next");
                break;
            }
            case 4: {
                if (m.sessions.size() <= 1) break;
                this.wm.sourceClicked();
                int i = 0;
                for (int k = 0; k < m.sessions.size(); ++k) {
                    if (!m.sessions.get((int)k).id.equals(m.sessionId)) continue;
                    i = k;
                }
                bridge.select(m.sessions.get((int)((i + 1) % m.sessions.size())).id);
                break;
            }
            case 5: {
                if (!m.canSeek || m.durationMs <= 0L || !(hit.w > 0.0f)) break;
                float f = Math.max(0.0f, Math.min(1.0f, (mx - hit.x) / hit.w));
                bridge.seek((long)(f * (float)m.durationMs));
                break;
            }
        }
    }

    private static String time(long ms) {
        long sec = ms / 1000L;
        return sec / 60L + ":" + (sec % 60L < 10L ? "0" : "") + sec % 60L;
    }

    float[] barsForTest() {
        return this.bars;
    }
}


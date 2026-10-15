/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 */
package com.furiah.visuals.module.ui.scoreboard;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.hud.HudPosition;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRules;
import com.furiah.visuals.module.watermark.Spring;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;

final class ScoreboardRenderer {
    private static final Comparator<Line> BY_Y = new Comparator<Line>(){

        @Override
        public int compare(Line a, Line b) {
            return Float.compare(a.y, b.y);
        }
    };
    private static final int BURST = 6;
    private final Map<String, Line> lines = new HashMap<String, Line>();
    private final List<Line> drawList = new ArrayList<Line>();
    private String title = "";
    private String oldTitle;
    private float titleMix = 1.0f;
    private float panelW = -1.0f;
    private float panelH = -1.0f;
    private float titleH = -1.0f;
    private float shown;
    private int presentCount;
    float lastX;
    float lastY;
    float lastW;
    float lastH;
    private float avoidX;
    private float avoidY;
    private float avoidW;
    private float avoidH;
    private boolean avoiding;
    private final Spring push = new Spring();

    ScoreboardRenderer() {
    }

    void update(String newTitle, List<Entry> entries, float dt, float speed) {
        boolean none;
        boolean bl = none = entries == null;
        float f = speed <= 0.0f ? (none ? 0.0f : 1.0f) : (this.shown = Easing.approach(this.shown, none ? 0.0f : 1.0f, 10.0f * speed, dt));
        if (none) {
            for (Line l : this.lines.values()) {
                l.present = false;
            }
            this.animate(dt, speed, false);
            return;
        }
        int changes = 0;
        if (!newTitle.equals(this.title)) {
            this.oldTitle = this.title.isEmpty() ? null : this.title;
            this.title = newTitle;
            this.titleMix = this.oldTitle == null ? 1.0f : 0.0f;
        }
        for (Line l : this.lines.values()) {
            l.present = false;
        }
        int i = 0;
        while (i < entries.size()) {
            Entry e = entries.get(i);
            Line l = this.lines.get(e.key);
            String score = Integer.toString(e.score);
            if (l == null) {
                l = new Line(e.key);
                l.text = e.text;
                l.score = score;
                l.y = i;
                this.lines.put(e.key, l);
                ++changes;
            } else {
                if (!l.text.equals(e.text)) {
                    l.oldText = l.text;
                    l.text = e.text;
                    l.textMix = 0.0f;
                    l.rollText = ScoreboardRules.normalize(l.oldText).equals(ScoreboardRules.normalize(e.text)) && ScoreboardRenderer.formatting(l.oldText).equals(ScoreboardRenderer.formatting(e.text));
                    ++changes;
                }
                if (!l.score.equals(score)) {
                    l.oldScore = l.score;
                    l.score = score;
                    l.roll = 0.0f;
                    ++changes;
                }
            }
            l.present = true;
            l.index = i++;
        }
        this.presentCount = entries.size();
        this.animate(dt, speed, changes > 6);
    }

    private void animate(float dt, float speed, boolean burst) {
        boolean instant = speed <= 0.0f || burst;
        Iterator<Line> it = this.lines.values().iterator();
        while (it.hasNext()) {
            Line l = it.next();
            float target = l.present ? 1.0f : 0.0f;
            float f = l.appear = instant ? target : Easing.approach(l.appear, target, 11.0f * speed, dt);
            if (l.present) {
                l.y = instant || Float.isNaN(l.y) ? (float)l.index : Easing.approach(l.y, l.index, 14.0f * speed, dt);
            }
            l.textMix = instant ? 1.0f : Math.min(1.0f, l.textMix + dt * speed / 0.22f);
            float f2 = l.roll = instant ? 1.0f : Math.min(1.0f, l.roll + dt * speed / 0.3f);
            if (l.present || !(l.appear < 0.01f)) continue;
            it.remove();
        }
        this.titleMix = instant ? 1.0f : Math.min(1.0f, this.titleMix + dt * speed / 0.25f);
    }

    boolean visible() {
        return this.shown > 0.003f && (!this.lines.isEmpty() || this.presentCount > 0);
    }

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private static float width(Style st, String text) {
        return st.modFont ? HudFont.width(text) : (float)ScoreboardRenderer.font().func_78256_a(text);
    }

    private static void text(Style st, String text, float x, float y, int color) {
        if (color >>> 24 < 6) {
            return;
        }
        if (st.modFont) {
            HudFont.draw(text, x, y, color, st.shadow);
        } else {
            ScoreboardRenderer.font().func_175065_a(text, x, y, color, st.shadow);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        }
    }

    void avoid(float[] island, float k) {
        if (island == null) {
            this.avoidW = 0.0f;
            return;
        }
        this.avoidX = island[0] / k;
        this.avoidY = island[1] / k;
        this.avoidW = island[2] / k;
        this.avoidH = island[3] / k;
    }

    private float keepClear(float left, float top, float w, float h, float screenH, float dt, float speed) {
        float target = 0.0f;
        if (this.avoidW > 0.0f) {
            float gap = 3.0f;
            float slack = this.avoiding ? 4.0f : 0.0f;
            boolean bl = this.avoiding = left < this.avoidX + this.avoidW + slack && left + w > this.avoidX - slack && top < this.avoidY + this.avoidH + gap + slack && top + h > this.avoidY - gap - slack;
            if (this.avoiding) {
                boolean islandHigh = this.avoidY + this.avoidH / 2.0f < screenH / 2.0f;
                float to = islandHigh ? this.avoidY + this.avoidH + gap : this.avoidY - gap - h;
                target = Math.max(0.0f, Math.min(screenH - h, to)) - top;
            }
        } else {
            this.avoiding = false;
        }
        if (speed <= 0.0f || !this.push.isStarted()) {
            this.push.snap(target);
        } else {
            this.push.update(target, 18.0f * speed, dt);
        }
        return this.push.value;
    }

    void draw(Style st, HudLook look, float screenW, float screenH, HudPosition pos, float posScale, float alphaAll, float dt, float speed) {
        int base;
        float r;
        float top;
        float left;
        float alpha = alphaAll * Easing.outCubic(Math.min(1.0f, this.shown));
        if (alpha <= 0.003f) {
            return;
        }
        boolean instant = speed <= 0.0f;
        float lineH = 9.0f + st.spacing;
        float pad = st.themed ? st.pad : 2.0f;
        float gap = st.themed ? 6.0f : 4.0f;
        float nameW = 0.0f;
        float scoreW = 0.0f;
        int count = 0;
        for (Line l : this.lines.values()) {
            if (!l.present) continue;
            ++count;
            nameW = Math.max(nameW, ScoreboardRenderer.width(st, l.text));
            if (!st.showScores) continue;
            scoreW = Math.max(scoreW, ScoreboardRenderer.width(st, "\u00a7c" + l.score));
        }
        float titleW = st.showTitle ? ScoreboardRenderer.width(st, this.title) : 0.0f;
        float contentW = Math.max(titleW, nameW + (st.showScores ? gap + scoreW : 0.0f));
        float targetW = contentW + pad * 2.0f;
        float titleTarget = !st.showTitle ? 0.0f : (st.themed ? 9.0f + (st.strip ? pad + 4.0f : pad + (st.underline ? 2.0f : st.spacing / 2.0f)) : 10.0f);
        this.titleH = this.titleH < 0.0f || instant ? titleTarget : Easing.approach(this.titleH, titleTarget, 12.0f * speed, dt);
        float targetH = titleTarget + (float)count * lineH + (st.themed ? pad + (st.showTitle ? 0.0f : pad) : 0.0f);
        this.panelW = this.panelW < 0.0f || instant ? targetW : Easing.approach(this.panelW, targetW, 14.0f * speed, dt);
        this.panelH = this.panelH < 0.0f || instant ? targetH : Easing.approach(this.panelH, targetH, 12.0f * speed, dt);
        float w = this.panelW;
        float h = this.panelH;
        if (pos != null && pos.moved()) {
            float k = posScale;
            left = pos.x(screenW * k, w * k) / k;
            top = pos.y(screenH * k, h * k) / k;
        } else {
            float bottom = screenH / 2.0f + (float)count * 9.0f / 3.0f + (st.themed ? pad : 0.0f);
            top = bottom - h;
            left = screenW - (st.themed ? 3.0f : 1.0f) - w;
        }
        top += this.keepClear(left, top, w, h, screenH, dt, speed);
        this.lastX = left;
        this.lastY = top;
        this.lastW = w;
        this.lastH = h;
        float f = r = st.themed ? look.radius : 0.0f;
        if (st.themed) {
            HudPanel.background(left, top, w, h, r, look, alpha * st.bgOpacity);
            HudFont.setOnLight(look.colors.light && look.background && st.bgOpacity > 0.5f);
        } else if (look.background) {
            if (st.showTitle) {
                Ui.rect(left, top, w, this.titleH, ColorUtil.mulAlpha(0x60000000, alpha * st.bgOpacity));
            }
            Ui.rect(left, top + this.titleH, w, h - this.titleH, ColorUtil.mulAlpha(0x50000000, alpha * st.bgOpacity));
        }
        int n = base = st.themed && look.background && st.bgOpacity > 0.5f ? look.colors.text | 0xFF000000 : -1;
        if (st.showTitle) {
            float ty = top + (st.themed ? (st.strip ? pad * 0.5f + 2.5f : pad) : 1.0f);
            if (st.themed && st.strip && look.background) {
                Ui.roundRect(left + 2.0f, top + 2.0f, w - 4.0f, this.titleH - 3.0f, Math.max(0.0f, r - 2.0f), ColorUtil.mulAlpha(look.colors.text | 0xFF000000, 0.07f * alpha));
            }
            float e = Easing.outCubic(this.titleMix);
            if (this.oldTitle != null && this.titleMix < 1.0f) {
                this.drawTitle(st, this.oldTitle, left, w, pad, ty, ColorUtil.mulAlpha(base, alpha * (1.0f - e)));
            }
            float tw = this.drawTitle(st, this.title, left, w, pad, ty, ColorUtil.mulAlpha(base, alpha * (this.oldTitle != null ? e : 1.0f)));
            if (st.themed && st.underline) {
                float ux = st.titleCentered ? left + (w - tw) / 2.0f : left + pad;
                float uh = 1.5f / Ui.px;
                Ui.rect(ux, ty + 10.0f, tw, uh, ColorUtil.mulAlpha(look.colors.accent | 0xFF000000, 0.9f * alpha));
            }
        }
        this.drawList.clear();
        this.drawList.addAll(this.lines.values());
        Collections.sort(this.drawList, BY_Y);
        float y0 = top + this.titleH + (st.themed && !st.showTitle ? pad : 0.0f);
        float nameRight = left + w - pad - (st.showScores ? scoreW + gap : 0.0f);
        for (Line l : this.drawList) {
            float a;
            if (Float.isNaN(l.y) || (a = Easing.outCubic(Math.max(0.0f, Math.min(1.0f, l.appear)))) <= 0.01f) continue;
            float ly = y0 + l.y * lineH + st.spacing / 2.0f;
            float slide = (1.0f - a) * 8.0f;
            float la = alpha * a;
            float e = Easing.outCubic(l.textMix);
            if (l.oldText != null && l.textMix < 1.0f && l.rollText) {
                ScoreboardRenderer.rollName(st, l.oldText, l.text, e, left + pad + slide, nameRight + slide, ly, lineH, ColorUtil.mulAlpha(base, la));
            } else {
                if (l.oldText != null && l.textMix < 1.0f) {
                    ScoreboardRenderer.drawName(st, l.oldText, left + pad + slide, nameRight + slide, ly, ColorUtil.mulAlpha(base, la * (1.0f - e)));
                }
                ScoreboardRenderer.drawName(st, l.text, left + pad + slide, nameRight + slide, ly, ColorUtil.mulAlpha(base, la * (l.oldText != null && l.textMix < 1.0f ? e : 1.0f)));
            }
            if (!st.showScores) continue;
            ScoreboardRenderer.drawScore(st, l, left + w - pad + slide, ly, lineH, ColorUtil.mulAlpha(st.scoreColor | 0xFF000000, la));
        }
        if (st.themed) {
            HudFont.setOnLight(false);
            HudPanel.foreground(left, top, w, h, r, look, alpha);
        }
    }

    private float drawTitle(Style st, String t, float left, float w, float pad, float y, int color) {
        float tw = ScoreboardRenderer.width(st, t);
        float tx = st.titleCentered || !st.themed ? left + (w - tw) / 2.0f : left + pad;
        ScoreboardRenderer.text(st, t, tx, y, color);
        return tw;
    }

    private static void drawName(Style st, String t, float left, float right, float y, int color) {
        float tw = ScoreboardRenderer.width(st, t);
        float x = st.align == 1 ? left + (right - left - tw) / 2.0f : (st.align == 2 ? right - tw : left);
        ScoreboardRenderer.text(st, t, x, y, color);
    }

    private static void rollName(Style st, String old, String now, float e, float left, float right, float y, float lineH, int color) {
        int endNow;
        int start;
        int max = Math.min(old.length(), now.length());
        for (start = 0; start < max && old.charAt(start) == now.charAt(start); ++start) {
        }
        int endOld = old.length();
        for (endNow = now.length(); endOld > start && endNow > start && old.charAt(endOld - 1) == now.charAt(endNow - 1); --endOld, --endNow) {
        }
        while (start > 0 && Character.isDigit(now.charAt(start - 1)) && (start < 2 || now.charAt(start - 2) != '\u00a7')) {
            --start;
        }
        String prefix = now.substring(0, start);
        String midOld = old.substring(start, endOld);
        String midNow = now.substring(start, endNow);
        String suffix = now.substring(endNow);
        float wOld = ScoreboardRenderer.width(st, old);
        float wNow = ScoreboardRenderer.width(st, now);
        float tw = wOld + (wNow - wOld) * e;
        float x = st.align == 1 ? left + (right - left - tw) / 2.0f : (st.align == 2 ? right - tw : left);
        String codes = ScoreboardRenderer.formattingAt(prefix);
        float pw = ScoreboardRenderer.width(st, prefix);
        ScoreboardRenderer.text(st, prefix, x, y, color);
        float lift = lineH * 0.55f;
        ScoreboardRenderer.text(st, codes + midOld, x + pw, y - lift * e, ColorUtil.mulAlpha(color, 1.0f - e));
        ScoreboardRenderer.text(st, codes + midNow, x + pw, y + lift * (1.0f - e), ColorUtil.mulAlpha(color, e));
        float sOld = ScoreboardRenderer.width(st, prefix + midOld);
        float sNow = ScoreboardRenderer.width(st, prefix + midNow);
        ScoreboardRenderer.text(st, ScoreboardRenderer.formattingAt(prefix + midNow) + suffix, x + sOld + (sNow - sOld) * e, y, color);
    }

    private static String formattingAt(String s) {
        int lastColor = -1;
        StringBuilder styles = new StringBuilder();
        for (int i = 0; i < s.length() - 1; ++i) {
            if (s.charAt(i) != '\u00a7') continue;
            char c = Character.toLowerCase(s.charAt(i + 1));
            if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c == 'r') {
                lastColor = i;
                styles.setLength(0);
            } else if ("klmno".indexOf(c) >= 0) {
                styles.append('\u00a7').append(c);
            }
            ++i;
        }
        return (lastColor >= 0 ? s.substring(lastColor, lastColor + 2) : "") + styles;
    }

    private static String formatting(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length() - 1; ++i) {
            if (s.charAt(i) != '\u00a7') continue;
            sb.append(s.charAt(i + 1));
            ++i;
        }
        return sb.toString();
    }

    private static void drawScore(Style st, Line l, float right, float y, float lineH, int color) {
        String now = l.score;
        if (l.oldScore == null || l.roll >= 1.0f) {
            ScoreboardRenderer.text(st, "\u00a7r" + now, right - ScoreboardRenderer.width(st, now), y, color);
            return;
        }
        float e = Easing.outCubic(l.roll);
        float lift = lineH * 0.55f;
        String old = l.oldScore;
        if (old.length() != now.length()) {
            ScoreboardRenderer.text(st, old, right - ScoreboardRenderer.width(st, old), y - lift * e, ColorUtil.mulAlpha(color, 1.0f - e));
            ScoreboardRenderer.text(st, now, right - ScoreboardRenderer.width(st, now), y + lift * (1.0f - e), ColorUtil.mulAlpha(color, e));
            return;
        }
        float x = right;
        for (int i = now.length() - 1; i >= 0; --i) {
            String cNow = now.substring(i, i + 1);
            String cOld = old.substring(i, i + 1);
            float cw = ScoreboardRenderer.width(st, cNow);
            x -= cw;
            if (cNow.equals(cOld)) {
                ScoreboardRenderer.text(st, cNow, x, y, color);
                continue;
            }
            ScoreboardRenderer.text(st, cOld, x + (cw - ScoreboardRenderer.width(st, cOld)) / 2.0f, y - lift * e, ColorUtil.mulAlpha(color, 1.0f - e));
            ScoreboardRenderer.text(st, cNow, x, y + lift * (1.0f - e), ColorUtil.mulAlpha(color, e));
        }
    }

    void clear() {
        this.lines.clear();
        this.title = "";
        this.oldTitle = null;
        this.titleH = -1.0f;
        this.panelH = -1.0f;
        this.panelW = -1.0f;
        this.shown = 0.0f;
        this.presentCount = 0;
    }

    private static final class Line {
        final String key;
        String text = "";
        String oldText;
        float textMix = 1.0f;
        boolean rollText;
        String score = "";
        String oldScore;
        float roll = 1.0f;
        float appear;
        float y = Float.NaN;
        int index;
        boolean present;

        Line(String key) {
            this.key = key;
        }
    }

    static final class Style {
        boolean themed = true;
        boolean modFont = true;
        boolean shadow;
        boolean showTitle = true;
        boolean strip = true;
        boolean underline = true;
        boolean titleCentered = true;
        boolean showScores = true;
        boolean animate = true;
        int scoreColor = -43691;
        float pad = 3.0f;
        float spacing;
        float scale = 1.0f;
        float bgOpacity = 1.0f;
        int align;

        Style() {
        }
    }

    static final class Entry {
        final String key;
        final String text;
        final int score;

        Entry(String key, String text, int score) {
            this.key = key;
            this.text = text;
            this.score = score;
        }
    }
}


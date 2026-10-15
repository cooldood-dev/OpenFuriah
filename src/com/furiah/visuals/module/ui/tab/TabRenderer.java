/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.texture.ITextureObject
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.util.ResourceLocation
 */
package com.furiah.visuals.module.ui.tab;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.module.watermark.IslandIcons;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

final class TabRenderer {
    private static final int MAX_PLAYERS = 80;
    private static final int PER_COLUMN = 20;
    private static final float OPEN_SECONDS = 0.2f;
    private static final float CLOSE_SECONDS = 0.15f;
    private static final float STAGGER_TOTAL = 0.14f;
    private static final float ROW_FADE = 0.12f;
    private final Map<String, Row> rows = new HashMap<String, Row>();
    private final List<Row> order = new ArrayList<Row>();
    private Frame last;
    private Frame measuredFrame;
    private boolean measuredMod;
    private boolean measuredScores;
    private float measuredPx;
    private float measuredNameW;
    private float measuredScoreW;
    private float open;
    private boolean opening;
    private float sinceOpen;
    float lastX;
    float lastY;
    float lastW;
    float lastH;
    private static final QuadBatch QUADS = new QuadBatch();

    TabRenderer() {
    }

    boolean visible() {
        return this.open > 0.003f && this.last != null;
    }

    float openAmount() {
        return this.open;
    }

    void update(Frame frame, float dt, float speed) {
        float target;
        boolean instant;
        boolean bl = instant = speed <= 0.0f;
        if (frame != null) {
            if (!this.opening) {
                this.opening = true;
                this.sinceOpen = 0.0f;
                if (this.open <= 0.003f) {
                    for (Row r : this.rows.values()) {
                        r.y = Float.NaN;
                        r.x = Float.NaN;
                    }
                }
            }
            this.last = frame;
            for (Row r : this.rows.values()) {
                r.present = false;
            }
            int n = Math.min(80, frame.entries.size());
            for (int i = 0; i < n; ++i) {
                Entry e = frame.entries.get(i);
                Row r = this.rows.get(e.key);
                if (r == null) {
                    r = new Row();
                    r.e = e;
                    r.appear = this.open > 0.5f && !instant ? 0.0f : 1.0f;
                    this.rows.put(e.key, r);
                } else {
                    if (r.e.score != e.score) {
                        r.oldScore = r.e.score;
                        r.scoreMix = 0.0f;
                    }
                    if (r.e.ping != e.ping && !TabRenderer.samePingText(r.e.ping, e.ping)) {
                        r.oldPing = r.e.ping;
                        r.pingMix = 0.0f;
                    }
                    if (!r.e.name.equals(e.name)) {
                        r.oldName = r.e.name;
                        r.nameMix = 0.0f;
                    }
                    r.e = e;
                }
                r.present = true;
            }
        } else {
            this.opening = false;
        }
        float f = target = this.opening ? 1.0f : 0.0f;
        this.open = instant ? target : (this.opening ? Math.min(1.0f, this.open + dt * speed / 0.2f) : Math.max(0.0f, this.open - dt * speed / 0.15f));
        this.sinceOpen += dt * Math.max(speed, 1.0E-4f);
        Iterator<Row> it = this.rows.values().iterator();
        while (it.hasNext()) {
            Row r = it.next();
            if (!this.opening) continue;
            float t = r.present ? 1.0f : 0.0f;
            r.appear = instant ? t : Easing.approach(r.appear, t, 11.0f * speed, dt);
            r.scoreMix = instant ? 1.0f : Math.min(1.0f, r.scoreMix + dt * speed / 0.25f);
            r.pingMix = instant ? 1.0f : Math.min(1.0f, r.pingMix + dt * speed / 0.25f);
            float f2 = r.nameMix = instant ? 1.0f : Math.min(1.0f, r.nameMix + dt * speed / 0.25f);
            if (r.present || !(r.appear < 0.01f)) continue;
            it.remove();
        }
        if (this.open <= 0.0f && !this.opening) {
            this.rows.clear();
            this.last = null;
        }
    }

    private static boolean samePingText(int a, int b) {
        return a == b;
    }

    private static FontRenderer font() {
        return Minecraft.func_71410_x().field_71466_p;
    }

    private static float width(Style st, String text) {
        return st.modFont ? HudFont.width(text) : (float)TabRenderer.font().func_78256_a(text);
    }

    private static void text(Style st, String t, float x, float y, int color, boolean shadow) {
        if (color >>> 24 < 6) {
            return;
        }
        if (st.modFont) {
            HudFont.draw(t, x, y, color, shadow);
        } else {
            TabRenderer.font().func_175065_a(t, x, y, color, shadow);
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
        }
    }

    static int pingColor(int ms) {
        return ms < 0 ? -5592406 : (ms < 80 ? -11141291 : (ms < 150 ? -171 : (ms < 250 ? -22016 : -43691)));
    }

    static String pingText(int ms) {
        return ms < 0 ? "?" : ms + "ms";
    }

    private static int level(int ms) {
        return ms < 0 ? 5 : (ms < 150 ? 0 : (ms < 300 ? 1 : (ms < 600 ? 2 : (ms < 1000 ? 3 : 4))));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    void draw(Style st, HudLook look, float screenW, float alphaAll, float dt, float speed) {
        Row row;
        int i;
        boolean shadow;
        List<String> footer;
        float gridW;
        if (this.last == null || this.open <= 0.003f) {
            return;
        }
        boolean instant = speed <= 0.0f;
        Frame f = this.last;
        float e = Easing.outCubic(this.open);
        float alpha = alphaAll * e;
        this.order.clear();
        for (Entry entry : f.entries) {
            Row r2 = this.rows.get(entry.key);
            if (r2 != null && r2.present) {
                this.order.add(r2);
            }
            if (this.order.size() != 80) continue;
            break;
        }
        int count = this.order.size();
        for (Row r : this.rows.values()) {
            if (r.present) continue;
            this.order.add(r);
        }
        if (f != this.measuredFrame || st.modFont != this.measuredMod || st.showScores != this.measuredScores || Ui.px != this.measuredPx) {
            void var12_16;
            this.measuredFrame = f;
            this.measuredMod = st.modFont;
            this.measuredScores = st.showScores;
            this.measuredPx = Ui.px;
            this.measuredNameW = 0.0f;
            this.measuredScoreW = 0.0f;
            boolean bl = false;
            while (var12_16 < count) {
                Row r;
                r = this.order.get((int)var12_16);
                this.measuredNameW = Math.max(this.measuredNameW, TabRenderer.width(st, r.e.name));
                if (st.showScores && f.scores == 1) {
                    this.measuredScoreW = Math.max(this.measuredScoreW, TabRenderer.width(st, " " + r.e.score));
                }
                ++var12_16;
            }
        }
        float f2 = this.measuredNameW;
        float scoreW = this.measuredScoreW;
        if (st.showScores && f.scores == 2) {
            scoreW = 90.0f;
        }
        float pingW = st.ping == 3 ? 0.0f : (st.ping == 0 ? 11.0f : (st.ping == 1 ? TabRenderer.width(st, "999ms") + 3.0f : 11.0f + TabRenderer.width(st, "999ms") + 3.0f));
        int rowsPer = count;
        int cols = 1;
        while (rowsPer > 20) {
            rowsPer = (count + ++cols - 1) / cols;
        }
        float pad = st.themed ? 3.0f : 0.0f;
        float rowH = st.themed ? 10.0f : 9.0f;
        float cell = (f.heads ? 9.0f : 0.0f) + f2 + scoreW + pingW + 3.0f + pad * 2.0f;
        float colW = Math.min((float)cols * cell, screenW - 50.0f) / (float)cols;
        float panelW = gridW = colW * (float)cols + (float)(cols - 1) * 5.0f;
        List<String> header = st.headerFooter ? f.header : null;
        List<String> list = footer = st.headerFooter ? f.footer : null;
        if (header != null) {
            for (String s : header) {
                panelW = Math.max(panelW, TabRenderer.width(st, s) + pad * 2.0f);
            }
        }
        if (footer != null) {
            for (String s : footer) {
                panelW = Math.max(panelW, TabRenderer.width(st, s) + pad * 2.0f);
            }
        }
        float cx = screenW / 2.0f;
        float top = 10.0f;
        GlStateManager.func_179094_E();
        float sy = 0.4f + 0.6f * e;
        float sx = 0.94f + 0.06f * e;
        GlStateManager.func_179109_b((float)cx, (float)top, (float)0.0f);
        GlStateManager.func_179152_a((float)sx, (float)sy, (float)1.0f);
        GlStateManager.func_179109_b((float)(-cx), (float)(-top), (float)0.0f);
        float y = top;
        float r3 = st.themed ? look.radius : 0.0f;
        HudFont.setOnLight(st.themed && look.colors.light && look.background && st.bgOpacity > 0.5f);
        int base = st.themed && look.background && st.bgOpacity > 0.5f ? look.colors.text | 0xFF000000 : -1;
        boolean bl = shadow = st.shadow && (!st.themed || !look.colors.light || !look.background);
        if (header != null && !header.isEmpty()) {
            float h = (float)header.size() * 9.0f + (st.themed ? pad * 2.0f : 1.0f);
            float hx = cx - panelW / 2.0f - (st.themed ? 0.0f : 1.0f);
            float hw = panelW + (st.themed ? 0.0f : 2.0f);
            TabRenderer.panel(st, look, hx, y - (st.themed ? 0.0f : 1.0f), hw, h, r3, alpha);
            float ty = y + (st.themed ? pad : 0.0f);
            for (String s : header) {
                TabRenderer.text(st, s, cx - TabRenderer.width(st, s) / 2.0f, ty, ColorUtil.mulAlpha(base, alpha), shadow);
                ty += 9.0f;
            }
            if (st.themed) {
                HudPanel.foreground(hx, y, hw, h, r3, look, alpha);
            }
            y += h + (st.themed ? 3.0f : 1.0f);
        }
        float gridX = cx - gridW / 2.0f;
        float gridH = (float)rowsPer * rowH + (st.themed ? pad * 2.0f : 0.0f);
        float px0 = cx - panelW / 2.0f - (st.themed ? 0.0f : 1.0f);
        float pw = panelW + (st.themed ? 0.0f : 2.0f);
        TabRenderer.panel(st, look, px0, y - (st.themed ? 0.0f : 1.0f), pw, gridH + (st.themed ? 0.0f : 1.0f), r3, alpha);
        float gridTop = y + (st.themed ? pad : 0.0f);
        float stagger = count <= 1 ? 0.0f : Math.min(0.012f, 0.14f / (float)count);
        QUADS.begin();
        for (i = 0; i < this.order.size(); ++i) {
            float a;
            row = this.order.get(i);
            if (i < count) {
                int col = i / rowsPer;
                int line = i % rowsPer;
                float tx = gridX + (float)col * (colW + 5.0f);
                float ty = gridTop + (float)line * rowH;
                if (Float.isNaN(row.x) || instant) {
                    row.x = tx;
                    row.y = ty;
                } else {
                    row.x = Easing.approach(row.x, tx, 14.0f * speed, dt);
                    row.y = Easing.approach(row.y, ty, 14.0f * speed, dt);
                }
            }
            if (Float.isNaN(row.x)) continue;
            float fadeIn = this.opening && !instant ? TabRenderer.clamp((this.sinceOpen - (float)i * stagger) / 0.12f) : 1.0f;
            row.rowAlpha = a = alpha * Easing.outCubic(Math.min(row.appear, fadeIn));
            if (a <= 0.01f) continue;
            float slide = (1.0f - Math.min(1.0f, row.appear)) * -8.0f;
            float rx = row.x + slide;
            if (st.themed) {
                if (row.e.me && st.highlightMe) {
                    QUADS.rect(rx, row.y, colW, rowH - 1.0f, ColorUtil.mulAlpha(look.colors.accent | 0xFF000000, 0.16f * a));
                    QUADS.rect(rx, row.y, 1.5f, rowH - 1.0f, ColorUtil.mulAlpha(look.colors.accent | 0xFF000000, 0.95f * a));
                } else if (st.alternate && i % rowsPer % 2 == 1) {
                    QUADS.rect(rx, row.y, colW, rowH - 1.0f, ColorUtil.mulAlpha(look.colors.text | 0xFF000000, 0.05f * a));
                }
            } else {
                QUADS.rect(rx, row.y, colW, 8.0f, ColorUtil.mulAlpha(0x20FFFFFF, a));
            }
            if (st.ping == 3 || st.ping == 1 || !st.themed) continue;
            TabRenderer.bars(rx + colW - 11.0f - pad, row.y, row.e.ping, a);
        }
        QUADS.end();
        if (f.heads) {
            Ui.beginImageBatch();
            try {
                for (i = 0; i < this.order.size(); ++i) {
                    row = this.order.get(i);
                    if (Float.isNaN(row.x) || row.rowAlpha <= 0.01f) continue;
                    float hx = row.x + (1.0f - Math.min(1.0f, row.appear)) * -8.0f + (st.themed ? pad : 0.0f);
                    TabRenderer.head(st, row.e, hx, row.y + (st.themed ? 0.5f : 0.0f), row.rowAlpha);
                }
            }
            finally {
                Ui.endImageBatch();
            }
        }
        if (st.modFont) {
            HudFont.beginBatch();
        }
        try {
            for (i = 0; i < this.order.size(); ++i) {
                row = this.order.get(i);
                if (Float.isNaN(row.x) || row.rowAlpha <= 0.01f) continue;
                this.drawRow(st, look, f, row, row.x + (1.0f - Math.min(1.0f, row.appear)) * -8.0f, row.y, colW, scoreW, pingW, pad, base, shadow);
            }
        }
        finally {
            if (st.modFont) {
                HudFont.endBatch();
            }
        }
        if (st.themed) {
            HudPanel.foreground(px0, y, pw, gridH, r3, look, alpha);
        }
        this.lastX = px0;
        this.lastY = top;
        this.lastW = pw;
        y += gridH + (st.themed ? 3.0f : 1.0f);
        if (footer != null && !footer.isEmpty()) {
            float h = (float)footer.size() * 9.0f + (st.themed ? pad * 2.0f : 1.0f);
            float hx = cx - panelW / 2.0f - (st.themed ? 0.0f : 1.0f);
            float hw = panelW + (st.themed ? 0.0f : 2.0f);
            TabRenderer.panel(st, look, hx, y - (st.themed ? 0.0f : 1.0f), hw, h, r3, alpha);
            float ty = y + (st.themed ? pad : 0.0f);
            for (String s : footer) {
                TabRenderer.text(st, s, cx - TabRenderer.width(st, s) / 2.0f, ty, ColorUtil.mulAlpha(base, alpha), shadow);
                ty += 9.0f;
            }
            if (st.themed) {
                HudPanel.foreground(hx, y, hw, h, r3, look, alpha);
            }
            y += h;
        }
        this.lastH = y - top;
        HudFont.setOnLight(false);
        GlStateManager.func_179121_F();
    }

    private static float clamp(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    private static void panel(Style st, HudLook look, float x, float y, float w, float h, float r, float alpha) {
        if (!look.background) {
            return;
        }
        if (st.themed) {
            HudPanel.background(x, y, w, h, r, look, alpha * st.bgOpacity);
        } else {
            Ui.rect(x, y, w, h, ColorUtil.mulAlpha(Integer.MIN_VALUE, alpha * st.bgOpacity));
        }
    }

    private static void bars(float x, float y, int ms, float a) {
        int lvl = TabRenderer.level(ms);
        int filled = lvl == 5 ? 0 : 5 - lvl;
        int color = TabRenderer.pingColor(ms);
        for (int b = 0; b < 5; ++b) {
            float bh = 2.0f + (float)b * 1.25f;
            int c = b < filled ? color | 0xFF000000 : 0x40FFFFFF;
            QUADS.rect(x + (float)b * 2.0f, y + 7.5f - bh, 1.25f, bh, ColorUtil.mulAlpha(c, a));
        }
    }

    private void drawRow(Style st, HudLook look, Frame f, Row row, float x, float y, float colW, float scoreW, float pingW, float pad, int base, boolean shadow) {
        float a = row.rowAlpha;
        Entry en = row.e;
        float tx = x + (st.themed ? pad : 0.0f);
        float ty = y + (st.themed ? 1.0f : 0.0f);
        if (f.heads) {
            tx += 9.0f;
        }
        float right = x + colW - (st.themed ? pad : 0.0f);
        float scoreRight = right - pingW - 1.0f;
        float nameMax = scoreRight - (st.showScores && f.scores != 0 ? scoreW + 1.0f : 0.0f) - tx;
        int nameColor = en.spectator ? ColorUtil.mulAlpha(base, 0.56f) : base;
        String name = TabRenderer.fit(st, en.spectator ? "\u00a7o" + en.name : en.name, nameMax);
        float nm = Easing.outCubic(row.nameMix);
        if (row.oldName != null && row.nameMix < 1.0f) {
            TabRenderer.text(st, TabRenderer.fit(st, en.spectator ? "\u00a7o" + row.oldName : row.oldName, nameMax), tx, ty, ColorUtil.mulAlpha(nameColor, a * (1.0f - nm)), shadow);
            TabRenderer.text(st, name, tx, ty, ColorUtil.mulAlpha(nameColor, a * nm), shadow);
        } else if (en.me && st.names != null && a * 255.0f >= 6.0f) {
            NametagElement.drawLine(st.names, st.modFont, name, tx, ty, ColorUtil.mulAlpha(nameColor, a), shadow);
            if (!st.modFont) {
                GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.func_179147_l();
                GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            }
        } else {
            TabRenderer.text(st, name, tx, ty, ColorUtil.mulAlpha(nameColor, a), shadow);
        }
        float pingX = right;
        if (st.ping != 3) {
            if (st.ping == 0 || st.ping == 2) {
                if (!st.themed) {
                    TabRenderer.vanillaBars(right - 11.0f, y, en.ping, a);
                }
                pingX = right - 12.0f;
            }
            if (st.ping == 1 || st.ping == 2) {
                float pm = Easing.outCubic(row.pingMix);
                String now = TabRenderer.pingText(en.ping);
                if (row.pingMix < 1.0f) {
                    String old = TabRenderer.pingText(row.oldPing);
                    TabRenderer.text(st, "\u00a7r" + old, pingX - TabRenderer.width(st, old), ty, ColorUtil.mulAlpha(TabRenderer.pingColor(row.oldPing), a * (1.0f - pm)), shadow);
                }
                TabRenderer.text(st, "\u00a7r" + now, pingX - TabRenderer.width(st, now), ty, ColorUtil.mulAlpha(TabRenderer.pingColor(en.ping), a * (row.pingMix < 1.0f ? pm : 1.0f)), shadow);
            }
        }
        if (st.showScores && f.scores != 0 && !en.spectator) {
            float sx = Math.max(tx, scoreRight - scoreW);
            if (f.scores == 1) {
                float sm = Easing.outCubic(row.scoreMix);
                String now = "\u00a7e" + en.score;
                float sRight = scoreRight;
                if (row.scoreMix < 1.0f) {
                    String old = "\u00a7e" + row.oldScore;
                    TabRenderer.text(st, old, sRight - TabRenderer.width(st, old), ty - 4.0f * sm, ColorUtil.mulAlpha(-1, a * (1.0f - sm)), shadow);
                    TabRenderer.text(st, now, sRight - TabRenderer.width(st, now), ty + 4.0f * (1.0f - sm), ColorUtil.mulAlpha(-1, a * sm), shadow);
                } else {
                    TabRenderer.text(st, now, sRight - TabRenderer.width(st, now), ty, ColorUtil.mulAlpha(-1, a), shadow);
                }
            } else {
                TabRenderer.hearts(st, en.score, sx, ty, Math.min(scoreW, scoreRight - sx), a, shadow);
            }
        }
    }

    private static String fit(Style st, String t, float maxW) {
        if (maxW <= 0.0f) {
            return "";
        }
        if (TabRenderer.width(st, t) <= maxW + 0.5f) {
            return t;
        }
        return st.modFont ? HudFont.trimToWidth(t, maxW) : TabRenderer.font().func_78269_a(t, (int)maxW);
    }

    private static void head(Style st, Entry en, float x, float y, float a) {
        if (en.skin == null) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        mc.func_110434_K().func_110577_a(en.skin);
        ITextureObject t = mc.func_110434_K().func_110581_b(en.skin);
        if (t == null) {
            return;
        }
        int id = t.func_110552_b();
        int c = ColorUtil.mulAlpha(-1, a);
        float v0 = en.upsideDown ? 0.25f : 0.125f;
        float v1 = en.upsideDown ? 0.125f : 0.25f;
        Ui.roundedImagePair(id, x, y, 8.0f, 8.0f, st.roundedHeads ? 1.6f : 0.0f, 0.125f, v0, 0.25f, v1, st.hat && en.hat, 0.625f, v0, 0.75f, v1, c);
    }

    private static void vanillaBars(float x, float y, int ms, float a) {
        Minecraft.func_71410_x().func_110434_K().func_110577_a(Gui.field_110324_m);
        GlStateManager.func_179098_w();
        GlStateManager.func_179147_l();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)a);
        int lvl = TabRenderer.level(ms);
        float u0 = 0.0f;
        float v0 = (176.0f + (float)lvl * 8.0f) / 256.0f;
        float u1 = 0.0390625f;
        float v1 = (184.0f + (float)lvl * 8.0f) / 256.0f;
        Tessellator tess = Tessellator.func_178181_a();
        WorldRenderer wr = tess.func_178180_c();
        wr.func_181668_a(7, DefaultVertexFormats.field_181707_g);
        wr.func_181662_b((double)x, (double)(y + 8.0f), 0.0).func_181673_a((double)u0, (double)v1).func_181675_d();
        wr.func_181662_b((double)(x + 10.0f), (double)(y + 8.0f), 0.0).func_181673_a((double)u1, (double)v1).func_181675_d();
        wr.func_181662_b((double)(x + 10.0f), (double)y, 0.0).func_181673_a((double)u1, (double)v0).func_181675_d();
        wr.func_181662_b((double)x, (double)y, 0.0).func_181673_a((double)u0, (double)v0).func_181675_d();
        tess.func_78381_a();
        GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    private static void hearts(Style st, int score, float x, float y, float w, float a, boolean shadow) {
        int full = score / 2;
        boolean half = score % 2 == 1;
        int shown = Math.max(10, (score + 1) / 2);
        float step = Math.min((w - 2.0f) / (float)shown, 9.0f);
        if (step > 3.0f) {
            for (int i = 0; i < shown; ++i) {
                float hx = x + (float)i * step;
                IslandIcons.draw(IslandIcons.Icon.HEART, hx, y - 0.5f, 8.0f, ColorUtil.mulAlpha(0x40FFFFFF, a));
                if (i < full) {
                    IslandIcons.draw(IslandIcons.Icon.HEART, hx, y - 0.5f, 8.0f, ColorUtil.mulAlpha(i >= 10 ? -11443 : -45747, a));
                    continue;
                }
                if (i != full || !half) continue;
                IslandIcons.draw(IslandIcons.Icon.HEART, hx, y - 0.5f, 8.0f, ColorUtil.mulAlpha(-45747, 0.5f * a));
            }
        } else {
            float f = Math.max(0.0f, Math.min(1.0f, (float)score / 20.0f));
            int color = 0xFF000000 | (int)((1.0f - f) * 255.0f) << 16 | (int)(f * 255.0f) << 8;
            String s = (float)score / 2.0f + "hp";
            TabRenderer.text(st, s, x + (w - TabRenderer.width(st, s)) / 2.0f, y, ColorUtil.mulAlpha(color, a), shadow);
        }
    }

    void clear() {
        this.rows.clear();
        this.last = null;
        this.open = 0.0f;
        this.opening = false;
    }

    static final class QuadBatch {
        private final float[] xs = new float[4096];
        private final int[] colors = new int[1024];
        private int n;

        QuadBatch() {
        }

        void begin() {
            this.n = 0;
        }

        void rect(float x, float y, float w, float h, int color) {
            if (this.n == this.colors.length || color >>> 24 == 0) {
                return;
            }
            int i = this.n * 4;
            this.xs[i] = x;
            this.xs[i + 1] = y;
            this.xs[i + 2] = w;
            this.xs[i + 3] = h;
            this.colors[this.n++] = color;
        }

        void end() {
            if (this.n == 0) {
                return;
            }
            float al = Ui.alpha();
            GlStateManager.func_179090_x();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            Tessellator tess = Tessellator.func_178181_a();
            WorldRenderer wr = tess.func_178180_c();
            wr.func_181668_a(7, DefaultVertexFormats.field_181706_f);
            for (int k = 0; k < this.n; ++k) {
                int c = al < 1.0f ? ColorUtil.mulAlpha(this.colors[k], al) : this.colors[k];
                int ca = c >>> 24;
                int cr = c >> 16 & 0xFF;
                int cg = c >> 8 & 0xFF;
                int cb = c & 0xFF;
                float x = this.xs[k * 4];
                float y = this.xs[k * 4 + 1];
                float w = this.xs[k * 4 + 2];
                float h = this.xs[k * 4 + 3];
                wr.func_181662_b((double)x, (double)(y + h), 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
                wr.func_181662_b((double)(x + w), (double)(y + h), 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
                wr.func_181662_b((double)(x + w), (double)y, 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
                wr.func_181662_b((double)x, (double)y, 0.0).func_181669_b(cr, cg, cb, ca).func_181675_d();
            }
            tess.func_78381_a();
            GlStateManager.func_179098_w();
            this.n = 0;
        }
    }

    private static final class Row {
        Entry e;
        float x = Float.NaN;
        float y = Float.NaN;
        float appear;
        boolean present;
        int oldScore;
        float scoreMix = 1.0f;
        int oldPing;
        float pingMix = 1.0f;
        String oldName;
        float nameMix = 1.0f;
        float rowAlpha;

        private Row() {
        }
    }

    static final class Style {
        boolean themed = true;
        boolean modFont = true;
        boolean shadow = true;
        boolean roundedHeads = true;
        boolean hat = true;
        boolean alternate = true;
        boolean highlightMe = true;
        boolean headerFooter = true;
        boolean showScores = true;
        int ping;
        float bgOpacity = 1.0f;
        NametagElement names;

        Style() {
        }
    }

    static final class Frame {
        final List<Entry> entries = new ArrayList<Entry>();
        List<String> header;
        List<String> footer;
        boolean heads;
        int scores;

        Frame() {
        }
    }

    static final class Entry {
        final String key;
        String name = "";
        ResourceLocation skin;
        int ping;
        int score;
        boolean spectator;
        boolean hat = true;
        boolean upsideDown;
        boolean me;

        Entry(String key) {
            this.key = key;
        }
    }
}


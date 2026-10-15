/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ui;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPanel;
import com.furiah.visuals.module.ui.UiModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;

final class LookPreviewWidget
extends Widget {
    private static final String[] BOARD = new String[]{"\u00a7e\u00a7lFURIAH \u00a7r\u00a77\u00a7o(sample)", "\u00a7fKills: \u00a7a12", "\u00a7fMap: \u00a7bGlacier", "\u00a7c\u2764 \u00a7f20  \u00a76\u272b \u00a77Rank  \u00a7d\u2694", "\u00a7nunderline\u00a7r \u00a7mstrike\u00a7r \u00a7kobfus\u00a7r"};
    private static final String CHAT = "\u00a77<\u00a7bSteve\u00a77> \u00a7fhello \u00a7e\u00a7lworld\u00a7r \u00a7a\u00a7o:)";
    private static final String PILL = "\u00a7d\u00a7lFV \u00a78\u00b7 \u00a7fThemed";
    private final UiModule module;
    private final HudLook board = new HudLook();
    private final HudLook chat = new HudLook();
    private final HudLook pill = new HudLook();

    LookPreviewWidget(UiModule module) {
        this.module = module;
    }

    @Override
    public float height() {
        return 104.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        float top = this.y + 4.0f;
        float h = this.height() - 8.0f;
        Ui.gradientV(this.x, top, this.w, h, 8.0f, -8804632, -10580930);
        this.board.update(HudLook.Mode.SAME, true, 0.85f, 4.0f, true, WaterMarkModule.GlassMode.OFF, HudLook.Glint.SAME, Ui.px, dt);
        this.chat.update(HudLook.Mode.SAME, true, 0.85f, 4.0f, true, WaterMarkModule.GlassMode.OFF, HudLook.Glint.SAME, Ui.px, dt);
        this.pill.update(HudLook.Mode.SAME, true, 0.85f, 4.0f, true, WaterMarkModule.GlassMode.OFF, HudLook.Glint.SAME, Ui.px, dt);
        this.pill.glass = false;
        this.chat.glass = false;
        this.board.glass = false;
        float alpha = Ui.alpha();
        HudFont.setOnLight(this.board.colors.light);
        float bw = 0.0f;
        for (String s : BOARD) {
            bw = Math.max(bw, HudFont.width(s));
        }
        float bh = (float)BOARD.length * 10.0f + 8.0f;
        float bx = this.x + this.w - (bw += 12.0f) - 10.0f;
        float by = top + (h - bh) / 2.0f;
        HudPanel.background(bx, by, bw, bh, this.board.radius, this.board, alpha);
        for (int i = 0; i < BOARD.length; ++i) {
            float ty = by + 4.0f + (float)i * 10.0f;
            if (i == 0) {
                HudFont.drawCentered(BOARD[i], bx + bw / 2.0f, ty, this.board.colors.text | 0xFF000000, false);
                continue;
            }
            HudFont.draw(BOARD[i], bx + 6.0f, ty, this.board.colors.text | 0xFF000000, false);
        }
        HudPanel.foreground(bx, by, bw, bh, this.board.radius, this.board, alpha);
        float cw = HudFont.width(CHAT) + 12.0f;
        float ch = 13.0f;
        float cx = this.x + 10.0f;
        float cy = top + h - ch - 10.0f;
        HudPanel.background(cx, cy, cw, ch, this.chat.radius, this.chat, alpha);
        HudFont.draw(CHAT, cx + 6.0f, cy + 2.5f, this.chat.colors.text | 0xFF000000, !this.chat.colors.light);
        HudPanel.foreground(cx, cy, cw, ch, this.chat.radius, this.chat, alpha);
        float pw = HudFont.width(PILL) + 16.0f;
        float ph = 15.0f;
        float pxl = this.x + 10.0f;
        float pyl = top + 10.0f;
        HudPanel.background(pxl, pyl, pw, ph, ph / 2.0f, this.pill, alpha);
        HudFont.draw(PILL, pxl + 8.0f, pyl + 3.5f, this.pill.colors.text | 0xFF000000, false);
        HudPanel.foreground(pxl, pyl, pw, ph, ph / 2.0f, this.pill, alpha);
        HudFont.setOnLight(false);
        Ui.textMiddle("The island's look, glint and the mod font", this.x + 10.0f, top + h / 2.0f, 8.0f, -6050627, false);
    }
}


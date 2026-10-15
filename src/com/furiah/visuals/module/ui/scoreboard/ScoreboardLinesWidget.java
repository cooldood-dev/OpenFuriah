/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.scoreboard.ScoreObjective
 */
package com.furiah.visuals.module.ui.scoreboard;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.hud.HudFont;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRules;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.scoreboard.ScoreObjective;

final class ScoreboardLinesWidget
extends RowWidget {
    private static final float HEAD = 14.0f;
    private static final float ROW = 13.0f;
    private final ScoreboardElement element;
    private final List<String> texts = new ArrayList<String>();
    private String title = "\u00a7e\u00a7lFURIAH GAMES";
    private boolean sample;
    private float[] hovers = new float[0];

    ScoreboardLinesWidget(ScoreboardElement element) {
        this.element = element;
    }

    private void refresh() {
        this.texts.clear();
        ScoreObjective objective = ScoreboardElement.currentObjective();
        if (objective != null) {
            this.sample = false;
            this.title = objective.func_96678_d();
            for (String[] line : ScoreboardElement.linesOf(objective)) {
                this.texts.add(line[0]);
            }
        } else {
            this.sample = true;
            this.title = "\u00a7e\u00a7lFURIAH GAMES";
            for (String[] line : ScoreboardElement.SAMPLE) {
                this.texts.add(line[0]);
            }
        }
        if (this.hovers.length != this.texts.size()) {
            this.hovers = new float[this.texts.size()];
        }
    }

    private String scope() {
        return this.sample || this.element.allServers.get() ? "*" : ScoreboardRules.scope(this.title);
    }

    @Override
    public float height() {
        this.refresh();
        return 18.0f + (float)this.texts.size() * 13.0f + 4.0f;
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.refresh();
        String where = this.sample ? "No scoreboard here: the sample's lines hide on every server" : (this.element.allServers.get() ? "Hiding on every server" : "Hiding on this server, for this scoreboard");
        Ui.text(where, this.x, this.y + 2.0f, 8.0f, Theme.TEXT_MUTED);
        float boxY = this.y + 14.0f;
        float boxH = (float)this.texts.size() * 13.0f + 8.0f;
        Ui.surface(this.x, boxY, this.w, boxH, 7.0f, Theme.SURFACE);
        HudFont.setOnLight(Theme.LIGHT);
        for (int i = 0; i < this.texts.size(); ++i) {
            boolean quick;
            String t = this.texts.get(i);
            float ry = boxY + 4.0f + (float)i * 13.0f;
            boolean over = mx >= this.x && mx < this.x + this.w && my >= ry && my < ry + 13.0f;
            this.hovers[i] = Easing.approach(this.hovers[i], over ? 1.0f : 0.0f, 16.0f, dt);
            if (this.hovers[i] > 0.01f) {
                Ui.roundRect(this.x + 3.0f, ry, this.w - 6.0f, 13.0f, 4.0f, ColorUtil.withAlpha(Theme.TEXT, 0.05f * this.hovers[i]));
            }
            boolean hidden = (quick = this.element.hiddenByQuickRule(t)) || this.element.rules.hidden(ScoreboardRules.scope(this.title), ScoreboardRules.normalize(t));
            ScoreboardLinesWidget.drawEye(this.x + 12.0f, ry + 6.5f, !hidden, hidden ? Theme.TEXT_MUTED : accent);
            float tx = this.x + 24.0f;
            Ui.pushAlpha(hidden ? 0.4f : 1.0f);
            String shown = ScoreboardRules.normalize(t).isEmpty() ? "\u00a77\u00a7o(blank line)" : t;
            HudFont.draw(shown, tx, ry + 2.0f, Theme.TEXT | 0xFF000000, false);
            float tw = HudFont.width(shown);
            if (hidden) {
                Ui.rect(tx, ry + 6.5f - 0.5f, tw, 1.0f, ColorUtil.withAlpha(Theme.TEXT, 0.8f));
            }
            Ui.popAlpha();
            if (!quick) continue;
            Ui.text("quick rule", tx + tw + 6.0f, ry + 3.0f, 7.0f, Theme.TEXT_MUTED);
        }
        HudFont.setOnLight(false);
    }

    private static void drawEye(float cx, float cy, boolean open, int color) {
        float w = 10.0f;
        float h = 6.0f;
        Ui.outline(cx - w / 2.0f, cy - h / 2.0f, w, h, h / 2.0f, 1.1f, color);
        Ui.circle(cx, cy, 1.6f, color);
        if (!open) {
            Ui.line(cx - 5.5f, cy + 4.0f, cx + 5.5f, cy - 4.0f, 1.2f, true, color);
        }
    }

    private int rowAt(float mx, float my) {
        float boxY = this.y + 14.0f;
        for (int i = 0; i < this.texts.size(); ++i) {
            float ry = boxY + 4.0f + (float)i * 13.0f;
            if (!(mx >= this.x) || !(mx < this.x + this.w) || !(my >= ry) || !(my < ry + 13.0f)) continue;
            return i;
        }
        return -1;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        int i = this.rowAt(mx, my);
        if (i >= 0) {
            String t = this.texts.get(i);
            if (this.element.hiddenByQuickRule(t)) {
                ModSounds.gui(Sfx.ERROR);
                return true;
            }
            String n = ScoreboardRules.normalize(t);
            String scope = this.scope();
            boolean hidden = this.element.rules.hidden(ScoreboardRules.scope(this.title), n);
            this.element.rules.set(scope, n, !hidden);
            ModSounds.gui(hidden ? Sfx.TOGGLE_ON : Sfx.TOGGLE_OFF);
        }
        return true;
    }

    @Override
    public String tooltip(float mx, float my) {
        int i = this.rowAt(mx, my);
        if (i < 0) {
            return null;
        }
        String t = this.texts.get(i);
        if (this.element.hiddenByQuickRule(t)) {
            return "Hidden by a quick rule below";
        }
        String n = ScoreboardRules.normalize(t);
        return (n.isEmpty() ? "Blank lines" : "Matches lines like \"" + n + "\"") + " (# is any number)";
    }
}


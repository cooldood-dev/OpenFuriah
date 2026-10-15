/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.scoreboard.ScoreObjective
 */
package com.furiah.visuals.module.ui.scoreboard;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.hud.HudLook;
import com.furiah.visuals.hud.HudPosition;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRenderer;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardRules;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.scoreboard.ScoreObjective;

final class ScoreboardPreviewWidget
extends RowWidget {
    private static final float BOX_H = 150.0f;
    private static final String[] TESTS = new String[]{"Numbers", "Text", "Add Line", "Remove Line", "Live"};
    private final ScoreboardElement element;
    private final ScoreboardRenderer renderer = new ScoreboardRenderer();
    private final HudLook look = new HudLook();
    private final HudPosition place = new HudPosition("preview", "Preview");
    private final Pill[] pills = new Pill[TESTS.length];
    private final List<String[]> sample = new ArrayList<String[]>();
    private final Random random = new Random(7L);
    private boolean live;
    private boolean eventLine;
    private boolean mapChanged;
    private float testsH = 20.0f;

    ScoreboardPreviewWidget(ScoreboardElement element) {
        int i;
        this.element = element;
        for (i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        for (i = 0; i < ScoreboardElement.SAMPLE.length; ++i) {
            this.sample.add(new String[]{ScoreboardElement.SAMPLE[i][0], ScoreboardElement.SAMPLE[i][1], "sample" + i});
        }
        this.live = ScoreboardElement.currentObjective() != null;
        element.lastPreview = this;
    }

    @Override
    public float height() {
        return 156.0f + this.testsH + 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        List<String[]> lines;
        String title;
        ScoreObjective objective;
        float bx = this.x;
        float by = this.y;
        float bw = this.w;
        float bh = 150.0f;
        Ui.gradientV(bx, by, bw, bh, 8.0f, -8804632, -10580930);
        Object object = objective = this.live ? ScoreboardElement.currentObjective() : null;
        if (objective != null) {
            title = objective.func_96678_d();
            lines = new ArrayList<String[]>();
            for (String[] l : ScoreboardElement.linesOf(objective)) {
                lines.add(new String[]{l[0], l[1], l[2]});
            }
        } else {
            title = "\u00a7e\u00a7lFURIAH GAMES";
            lines = this.sample;
        }
        String scope = ScoreboardRules.scope(title);
        ArrayList<ScoreboardRenderer.Entry> entries = new ArrayList<ScoreboardRenderer.Entry>();
        for (String[] l : lines) {
            if (this.element.hidden(scope, l[0])) continue;
            entries.add(new ScoreboardRenderer.Entry(l[2], l[0], Integer.parseInt(l[1])));
        }
        float menuPx = Ui.px;
        float sf = new ScaledResolution(Minecraft.func_71410_x()).func_78325_e();
        float unitPx = sf * this.element.scale.getFloat();
        float fit = 1.0f;
        if (this.renderer.lastH > 0.0f && this.renderer.lastW > 0.0f) {
            fit = Math.min(1.0f, Math.min(bh * 0.9f * menuPx / (this.renderer.lastH * unitPx), bw * 0.75f * menuPx / (this.renderer.lastW * unitPx)));
        }
        float u = (unitPx *= fit) / menuPx;
        Ui.pushScissor(bx, by, bw, bh);
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)bx, (float)by, (float)0.0f);
        GlStateManager.func_179152_a((float)u, (float)u, (float)1.0f);
        Ui.px = unitPx;
        try {
            HudLook l = this.element.updateLook(this.look, unitPx, dt);
            l.glass = false;
            ScoreboardRenderer.Style s = this.element.style(l);
            float speed = this.element.speed();
            this.renderer.update(title, entries, dt, speed);
            float sw = bw / u;
            float sh = bh / u;
            if (this.renderer.lastW > 0.0f) {
                this.place.place(sw - this.renderer.lastW - 6.0f, (sh - this.renderer.lastH) / 2.0f, this.renderer.lastW, this.renderer.lastH, sw, sh);
            }
            this.renderer.draw(s, l, sw, sh, this.renderer.lastW > 0.0f ? this.place : null, 1.0f, Ui.alpha(), dt, speed);
        }
        finally {
            Ui.px = menuPx;
            GlStateManager.func_179121_F();
            Ui.popScissor();
            GlStateManager.func_179147_l();
            GlStateManager.func_179120_a((int)770, (int)771, (int)1, (int)771);
            GlStateManager.func_179118_c();
            GlStateManager.func_179131_c((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        String label = (objective != null ? "Live: the scoreboard shown now" : "Sample") + (fit < 0.99f ? " \u00b7 " + Math.round(fit * 100.0f) + "% of its size" : "");
        float lw = Ui.width(label, 7.6f) + 12.0f;
        Ui.roundRect(bx + 5.0f, by + 5.0f, lw, 13.0f, 6.5f, -1946157056);
        Ui.textMiddle(label, bx + 11.0f, by + 11.5f, 7.6f, -251658241, false);
        float tx = this.x;
        float ty = this.y + 150.0f + 6.0f;
        boolean hasLive = ScoreboardElement.currentObjective() != null;
        for (int i = 0; i < TESTS.length; ++i) {
            if (i == 4 && !hasLive) {
                this.pills[i].w = 0.0f;
                continue;
            }
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, TESTS[i]);
            this.pills[i].draw(TESTS[i], mx, my, dt, accent, i == 4 && this.live, i == 4 || !this.live || !hasLive);
            tx += tw + 5.0f;
        }
        this.testsH = ty - (this.y + 150.0f + 6.0f) + 20.0f;
    }

    @Override
    public boolean mouseDown(float mx, float my, int button) {
        if (button != 0 || !this.contains(mx, my)) {
            return false;
        }
        for (int i = 0; i < TESTS.length; ++i) {
            if (!(this.pills[i].w > 0.0f) || !this.pills[i].contains(mx, my)) continue;
            this.test(i);
            ModSounds.gui(Sfx.CLICK);
            return true;
        }
        return true;
    }

    void test(int i) {
        if (i == 4) {
            this.live = !this.live;
            return;
        }
        this.live = false;
        block0 : switch (i) {
            case 0: {
                for (String[] l : this.sample) {
                    if (!l[0].startsWith("Kills") && !l[0].startsWith("Coins") && (!l[0].startsWith("Deaths") || !this.random.nextBoolean())) continue;
                    String digits = l[0].replaceAll("[^0-9]", "");
                    int v = digits.isEmpty() ? 0 : Integer.parseInt(digits);
                    int nv = v + 1 + this.random.nextInt(l[0].startsWith("Coins") ? 40 : 3);
                    l[0] = l[0].replace(Integer.toString(v), Integer.toString(nv));
                }
                break;
            }
            case 1: {
                for (String[] l : this.sample) {
                    if (!l[0].startsWith("Map: ")) continue;
                    l[0] = this.mapChanged ? "Map: \u00a7bGlacier" : "Map: \u00a7aJungle Temple";
                }
                this.mapChanged = !this.mapChanged;
                break;
            }
            case 2: {
                if (this.eventLine) break;
                this.sample.add(3, new String[]{"\u00a7dEvent: \u00a7fDouble Coins", "7", "sampleEvent"});
                this.eventLine = true;
                break;
            }
            case 3: {
                for (int k = 0; k < this.sample.size(); ++k) {
                    if (!this.sample.get(k)[2].equals("sampleEvent")) continue;
                    this.sample.remove(k);
                    this.eventLine = false;
                    break block0;
                }
                break;
            }
        }
    }

    @Override
    public String tooltip(float mx, float my) {
        for (int i = 0; i < TESTS.length; ++i) {
            if (!(this.pills[i].w > 0.0f) || !this.pills[i].contains(mx, my)) continue;
            switch (i) {
                case 0: {
                    return "Some scores change: their digits roll";
                }
                case 1: {
                    return "A line changes: it crossfades";
                }
                case 2: {
                    return "A line appears: it slides in, the panel grows";
                }
                case 3: {
                    return "That line goes: it slides out, the panel shrinks";
                }
            }
            return "The scoreboard shown now, or the sample";
        }
        return null;
    }

    static int muted() {
        return Theme.TEXT_MUTED;
    }
}


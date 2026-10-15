/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 */
package com.furiah.visuals.module.ui.nametag;

import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Pill;
import com.furiah.visuals.module.ui.RowWidget;
import com.furiah.visuals.module.ui.nametag.NametagElement;
import com.furiah.visuals.module.ui.scoreboard.ScoreboardElement;
import com.furiah.visuals.sound.ModSounds;
import com.furiah.visuals.sound.Sfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;

final class NametagPreviewWidget
extends RowWidget {
    private static final float BOX_H = 120.0f;
    private static final String[] TESTS = new String[]{"Behind Wall", "Sneak", "Distance", "Score"};
    private static final float[] DISTANCES = new float[]{1.0f, 0.62f, 0.38f};
    private final NametagElement element;
    private final Pill[] pills = new Pill[TESTS.length];
    private boolean behind;
    private boolean sneak;
    private boolean score;
    private int distance;
    private float testsH = 20.0f;

    NametagPreviewWidget(NametagElement element) {
        this.element = element;
        for (int i = 0; i < this.pills.length; ++i) {
            this.pills[i] = new Pill();
        }
        element.lastPreview = this;
    }

    @Override
    public float height() {
        return 126.0f + this.testsH + 2.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(float mx, float my, float dt, int accent) {
        float bx = this.x;
        float by = this.y;
        float bw = this.w;
        float bh = 120.0f;
        Ui.gradientV(bx, by, bw, bh, 8.0f, -7490334, -10580922);
        float menuPx = Ui.px;
        float d = DISTANCES[this.distance];
        float u = Math.min((bh - 18.0f) / 50.0f, bw / 300.0f) * d;
        float unitPx = u * menuPx;
        String me = NametagElement.myName();
        String[] names = new String[]{"\u00a7a" + me, "\u00a7c[RED] \u00a7fNetherNova", "\u00a76\u00a7lDAILY REWARDS"};
        NametagElement.Who[] who = new NametagElement.Who[]{NametagElement.Who.ME, NametagElement.Who.OTHER, NametagElement.Who.THING};
        Ui.pushScissor(bx, by, bw, bh);
        try {
            float groundY = by + bh - 10.0f;
            if (this.behind) {
                Ui.roundRect(bx + 10.0f, by + 20.0f, bw - 20.0f, bh - 34.0f, 4.0f, -9539981);
                Ui.rect(bx + 10.0f, by + 20.0f + (bh - 34.0f) / 2.0f, bw - 20.0f, 1.0f, 0x40000000);
            }
            for (int i = 0; i < 3; ++i) {
                boolean sneaking;
                float cx = bx + bw * (0.18f + 0.32f * (float)i);
                float figureH = 24.0f * u;
                float figureW = figureH * 0.42f;
                if (!this.behind) {
                    int body = i == 2 ? 0x55FFFFFF : -869585094;
                    Ui.roundRect(cx - figureW / 2.0f, groundY - figureH, figureW, figureH, figureW / 3.0f, body);
                    Ui.roundRect(cx - figureW * 0.45f, groundY - figureH - figureW * 0.85f, figureW * 0.9f, figureW * 0.9f, figureW * 0.2f, body);
                }
                float labelBottom = groundY - figureH - figureW * 0.95f - 4.0f;
                boolean bl = sneaking = this.sneak && i == 1;
                if (sneaking) {
                    labelBottom += 9.0f * u;
                }
                this.drawLabel(names[i], who[i], cx, labelBottom, u, unitPx, menuPx, sneaking);
                if (!this.score || i != 1 || sneaking) continue;
                NametagPreviewWidget.drawVanillaLabel("12 \u00a7c\u2764", cx, labelBottom + 11.0f * u, u, unitPx, menuPx, this.behind);
            }
        }
        finally {
            Ui.popScissor();
        }
        if (this.distance > 0) {
            String label = this.distance == 1 ? "Middle distance" : "Far away";
            float lw = Ui.width(label, 7.6f) + 12.0f;
            Ui.roundRect(bx + 5.0f, by + 5.0f, lw, 13.0f, 6.5f, -1946157056);
            Ui.textMiddle(label, bx + 11.0f, by + 11.5f, 7.6f, -251658241, false);
        }
        float tx = this.x;
        float ty = this.y + 120.0f + 6.0f;
        for (int i = 0; i < TESTS.length; ++i) {
            float tw = Ui.width(TESTS[i], 8.8f) + 20.0f;
            if (tx > this.x && tx + tw > this.x + this.w) {
                tx = this.x;
                ty += 25.0f;
            }
            this.pills[i].layout(tx, ty, TESTS[i]);
            boolean on = i == 0 && this.behind || i == 1 && this.sneak || i == 2 && this.distance > 0 || i == 3 && this.score;
            this.pills[i].draw(TESTS[i], mx, my, dt, accent, on, true);
            tx += tw + 5.0f;
        }
        this.testsH = ty - (this.y + 120.0f + 6.0f) + 20.0f;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawLabel(String str, NametagElement.Who who, float cx, float bottom, float u, float unitPx, float menuPx, boolean sneaking) {
        boolean themed;
        boolean bl = themed = who != NametagElement.Who.THING || this.element.holograms.get() == ScoreboardElement.Kind.THEMED;
        if (!themed) {
            NametagPreviewWidget.drawVanillaLabel(str, cx, bottom, u, unitPx, menuPx, this.behind);
            return;
        }
        float size = this.element.size.getFloat() / 100.0f;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)cx, (float)bottom, (float)0.0f);
        GlStateManager.func_179152_a((float)(u * size), (float)(u * size), (float)1.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)-8.0f, (float)0.0f);
        Ui.px = unitPx * size;
        try {
            this.element.renderer.drawFlat(str, who, sneaking, this.behind);
        }
        finally {
            Ui.px = menuPx;
            GlStateManager.func_179121_F();
            NametagPreviewWidget.restoreMenuState();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void drawVanillaLabel(String str, float cx, float bottom, float u, float unitPx, float menuPx, boolean behind) {
        FontRenderer fr = Minecraft.func_71410_x().field_71466_p;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b((float)cx, (float)bottom, (float)0.0f);
        GlStateManager.func_179152_a((float)u, (float)u, (float)1.0f);
        GlStateManager.func_179109_b((float)0.0f, (float)-8.0f, (float)0.0f);
        Ui.px = unitPx;
        try {
            int j = fr.func_78256_a(str) / 2;
            Ui.rect(-j - 1, -1.0f, 2 * j + 2, 9.0f, 0x40000000);
            fr.func_78276_b(str, -fr.func_78256_a(str) / 2, 0, behind ? 0x20FFFFFF : -1);
        }
        finally {
            Ui.px = menuPx;
            GlStateManager.func_179121_F();
            NametagPreviewWidget.restoreMenuState();
        }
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
                this.behind = !this.behind;
                break;
            }
            case 1: {
                this.sneak = !this.sneak;
                break;
            }
            case 2: {
                this.distance = (this.distance + 1) % DISTANCES.length;
                break;
            }
            case 3: {
                this.score = !this.score;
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
                    return "The names seen through a wall: the background and a faint name, as vanilla shows them";
                }
                case 1: {
                    return "The red player sneaks: a faint name at the head, never seen through walls";
                }
                case 2: {
                    return "Near, middle and far: the text is drawn for its size on the screen";
                }
            }
            return "Vanilla's score line under a name (it stays vanilla's)";
        }
        return null;
    }
}


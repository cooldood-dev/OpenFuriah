/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.render.ColorUtil;
import java.util.ArrayList;
import java.util.List;

public final class NoticeWidget
extends Widget {
    private static final float SIZE = 8.6f;
    private static final float LINE = 11.0f;
    private final Module module;
    private final List<String> lines = new ArrayList<String>();
    private String wrappedText;
    private float wrappedWidth;

    public NoticeWidget(Module module) {
        this.module = module;
    }

    @Override
    public boolean isVisible() {
        return this.module.getNotice() != null;
    }

    @Override
    public float height() {
        Module.Notice n = this.module.getNotice();
        if (n == null) {
            return this.lines.isEmpty() ? 0.0f : 18.0f + (float)this.lines.size() * 11.0f;
        }
        this.wrap(n.text);
        return 18.0f + (float)this.lines.size() * 11.0f;
    }

    private void wrap(String text) {
        float width = this.w - 40.0f;
        if (text.equals(this.wrappedText) && Math.abs(width - this.wrappedWidth) < 0.5f) {
            return;
        }
        this.wrappedText = text;
        this.wrappedWidth = width;
        this.lines.clear();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String tryLine;
            String string = tryLine = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Ui.width(tryLine, 8.6f) > width) {
                this.lines.add(line.toString());
                line.setLength(0);
                line.append(word);
                continue;
            }
            line.setLength(0);
            line.append(tryLine);
        }
        if (line.length() > 0) {
            this.lines.add(line.toString());
        }
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        Module.Notice n = this.module.getNotice();
        if (n == null) {
            return;
        }
        this.wrap(n.text);
        float h = this.height() - 8.0f;
        int tone = n.blocking ? Theme.DANGER : accent;
        Ui.roundRect(this.x, this.y + 2.0f, this.w, h, 8.0f, ColorUtil.withAlpha(tone, 0.12f));
        Ui.outline(this.x, this.y + 2.0f, this.w, h, 8.0f, 0.8f, ColorUtil.withAlpha(tone, 0.45f));
        float bx = this.x + 14.0f;
        float by = this.y + 2.0f + 7.0f + 5.5f;
        Ui.circle(bx, by, 6.5f, ColorUtil.withAlpha(tone, 0.9f));
        String mark = n.blocking ? "!" : "i";
        Ui.textMiddle(mark, bx - Ui.widthBold(mark, 8.4f) / 2.0f, by, 8.4f, -1, true);
        float ty = this.y + 2.0f + 7.0f;
        for (String line : this.lines) {
            Ui.text(line, this.x + 28.0f, ty, 8.6f, Theme.TEXT);
            ty += 11.0f;
        }
    }
}


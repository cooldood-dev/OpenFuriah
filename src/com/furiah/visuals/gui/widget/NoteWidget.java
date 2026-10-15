/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.gui.widget;

import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.Theme;
import com.furiah.visuals.gui.Ui;
import com.furiah.visuals.gui.widget.Widget;
import com.furiah.visuals.setting.Setting;
import java.util.ArrayList;
import java.util.List;

public final class NoteWidget
extends Widget {
    private final Setting setting;
    private final List<String> lines = new ArrayList<String>();
    private float wrappedFor = -1.0f;
    private float wrappedSize = -1.0f;

    private static float size() {
        return Density.compact() ? 7.4f : 8.0f;
    }

    private static float line() {
        return Density.compact() ? 10.0f : 11.0f;
    }

    public NoteWidget(Setting setting) {
        this.setting = setting;
    }

    private void wrap() {
        float size = NoteWidget.size();
        if (this.w == this.wrappedFor && size == this.wrappedSize || this.w <= 0.0f) {
            return;
        }
        this.wrappedFor = this.w;
        this.wrappedSize = size;
        this.lines.clear();
        StringBuilder line = new StringBuilder();
        for (String word : this.setting.getDescription().split(" ")) {
            String next;
            String string = next = line.length() == 0 ? word : line + " " + word;
            if (Ui.width(next, size) > this.w && line.length() > 0) {
                this.lines.add(line.toString());
                line.setLength(0);
                line.append(word);
                continue;
            }
            line.setLength(0);
            line.append(next);
        }
        if (line.length() > 0) {
            this.lines.add(line.toString());
        }
    }

    @Override
    public float height() {
        this.wrap();
        return (float)Math.max(1, this.lines.size()) * NoteWidget.line() + (Density.compact() ? 3.0f : 6.0f);
    }

    @Override
    public boolean isVisible() {
        return this.setting.isVisible();
    }

    @Override
    public void render(float mx, float my, float dt, int accent) {
        this.wrap();
        for (int i = 0; i < this.lines.size(); ++i) {
            Ui.text(this.lines.get(i), this.x, this.y + 2.0f + (float)i * NoteWidget.line(), NoteWidget.size(), Theme.TEXT_MUTED);
        }
    }
}

